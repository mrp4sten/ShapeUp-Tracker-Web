#!/usr/bin/env bash
# Applies the credentials in .env to a setup that already has data.
#
# PostgreSQL, the Keycloak admin and the realm users are created from .env only on the very first start
# (empty volume, missing realm). After that, editing .env changes nothing by itself. This script does the
# change where each credential really lives, then restarts the services that read them.
#
#   1. Database password  -> ALTER USER inside PostgreSQL
#   2. Keycloak admin     -> new password (and username, if KEYCLOAK_ADMIN changed) in the master realm
#   3. Your app user      -> created, or updated, in the shapeup realm
#   4. Keycloak and API   -> (re)started so they connect with the new database password
#
# Usage: edit .env, then run scripts/apply-env.sh. The stack may be running or stopped: the script starts each
# service in the order that works (database first, then Keycloak with the new password, then the rest).
# Do not run "docker compose up" between editing .env and running this script.
set -euo pipefail
cd "$(dirname "$0")/.."

[[ -f .env ]] || { echo "No .env found. Start with: cp .env.example .env" >&2; exit 1; }

# docker compose prefers variables exported by the shell over .env. Remember them to warn below.
declare -A from_shell=()
for var in DB_USERNAME DB_PASSWORD DB_PORT KEYCLOAK_ADMIN KEYCLOAK_ADMIN_PASSWORD \
           APP_USER APP_USER_EMAIL APP_USER_FIRST_NAME APP_USER_LAST_NAME APP_USER_PASSWORD; do
  [[ -n "${!var+set}" ]] && from_shell[$var]="${!var}"
done

# Exported so every docker compose call below uses the values of .env
set -a; source .env; set +a

for var in "${!from_shell[@]}"; do
  if [[ "${from_shell[$var]}" != "${!var:-}" ]]; then
    echo "Warning: your shell exports $var with a value different from .env. This script uses .env, but a plain" >&2
    echo "         'docker compose up' would use the shell's. Remove it from your shell profile, or run: unset $var" >&2
  fi
done

for var in DB_USERNAME DB_PASSWORD KEYCLOAK_ADMIN KEYCLOAK_ADMIN_PASSWORD \
           APP_USER APP_USER_EMAIL APP_USER_FIRST_NAME APP_USER_LAST_NAME APP_USER_PASSWORD; do
  [[ -n "${!var:-}" ]] || { echo "$var is missing or empty in .env (see .env.example)" >&2; exit 1; }
done

echo "1/4 Database password"
# Only the database is needed here; --wait returns once its health check passes
docker compose --progress quiet up -d --wait postgres
# Inside the container psql connects through the local socket, which needs no password, so this works even
# when the old password is unknown. The role name cannot change: it is the one the volume was created with.
docker compose exec -T postgres psql -v ON_ERROR_STOP=1 -q -U "$DB_USERNAME" -d postgres -v pw="$DB_PASSWORD" \
  <<< "ALTER USER CURRENT_USER PASSWORD :'pw';" \
  || { echo "    Could not sign in as '$DB_USERNAME'. DB_USERNAME must stay the user the database was created with." >&2; exit 1; }

# kcadm runs inside the Keycloak container; values travel as environment variables, not in the command line
kc() {
  docker compose exec -T -e KC_USER="$1" -e KC_PASS="$2" -e APP_USER -e APP_USER_EMAIL -e APP_USER_FIRST_NAME \
    -e APP_USER_LAST_NAME -e APP_USER_PASSWORD -e KEYCLOAK_ADMIN -e KEYCLOAK_ADMIN_PASSWORD keycloak bash -c "
      set -e
      export PATH=\$PATH:/opt/keycloak/bin
      kcadm.sh config credentials --server http://localhost:8180 --realm master --user \"\$KC_USER\" --password \"\$KC_PASS\" >/dev/null 2>&1
      $3" < /dev/null  # keep the terminal's input for the password prompt below
}

echo "2/4 Keycloak admin"
# (Re)created now, so it connects with the password just set. A Keycloak started before step 1 would still
# hold the old one.
echo "    Starting Keycloak (this can take a minute)"
docker compose --progress quiet up -d --wait --no-deps keycloak
admin_user="$KEYCLOAK_ADMIN"
admin_pass="$KEYCLOAK_ADMIN_PASSWORD"
if ! kc "$admin_user" "$admin_pass" "true"; then
  # .env already holds the new password, so ask for the one Keycloak still has
  echo "    Keycloak did not accept the admin in .env (normal if you just changed it)."
  read -rp  "    Current admin username [$KEYCLOAK_ADMIN]: " input; admin_user="${input:-$KEYCLOAK_ADMIN}"
  read -rsp "    Current admin password: " admin_pass; echo
  kc "$admin_user" "$admin_pass" "true" || { echo "    Wrong admin username or password." >&2; exit 1; }
fi
# Renaming keeps the same account, with its admin roles, instead of leaving a second admin behind
kc "$admin_user" "$admin_pass" '
  id=$(kcadm.sh get users -r master -q username="$KC_USER" -q exact=true --fields id --format csv --noquotes | head -1)
  if [ "$KC_USER" != "$KEYCLOAK_ADMIN" ]; then
    echo "    Renaming the admin $KC_USER to $KEYCLOAK_ADMIN"
    kcadm.sh update realms/master -s editUsernameAllowed=true
    kcadm.sh update "users/$id" -r master -s username="$KEYCLOAK_ADMIN" || failed=1
    kcadm.sh update realms/master -s editUsernameAllowed=false
    [ -z "${failed:-}" ]
  fi
  kcadm.sh set-password -r master --userid "$id" --new-password "$KEYCLOAK_ADMIN_PASSWORD"'

echo "3/4 Your app user ($APP_USER)"
# Renaming the realm's original "dev" user keeps its id (the token's sub), and with it the projects it owns.
# A brand-new user would start with no projects.
kc "$KEYCLOAK_ADMIN" "$KEYCLOAK_ADMIN_PASSWORD" '
  id_of() { kcadm.sh get users -r shapeup -q username="$1" -q exact=true --fields id --format csv --noquotes 2>/dev/null | head -1; }
  id=$(id_of "$APP_USER")
  if [ -z "$id" ] && [ "$APP_USER" != dev ] && [ -n "$(id_of dev)" ]; then
    id=$(id_of dev)
    echo "    Renaming the user dev to $APP_USER (same id, so it keeps its projects)"
  fi
  if [ -z "$id" ]; then
    echo "    Creating $APP_USER"
    kcadm.sh create users -r shapeup -s username="$APP_USER" -s enabled=true >/dev/null
    id=$(id_of "$APP_USER")
  fi
  # Usernames are read-only in this realm, so allow editing them only for this update
  kcadm.sh update realms/shapeup -s editUsernameAllowed=true
  kcadm.sh update "users/$id" -r shapeup -s username="$APP_USER" -s email="$APP_USER_EMAIL" -s emailVerified=true \
    -s firstName="$APP_USER_FIRST_NAME" -s lastName="$APP_USER_LAST_NAME" || failed=1
  kcadm.sh update realms/shapeup -s editUsernameAllowed=false
  [ -z "${failed:-}" ]
  kcadm.sh set-password -r shapeup --userid "$id" --new-password "$APP_USER_PASSWORD"'

echo "4/4 Starting the API and the UI"
# Recreates the API so it also uses the new database password. Images are not rebuilt.
docker compose --progress quiet up -d
echo "Done. Sign in at http://localhost:4200 as $APP_USER."
