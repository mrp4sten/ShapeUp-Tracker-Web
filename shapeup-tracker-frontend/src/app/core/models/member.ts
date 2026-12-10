import { ProjectRole } from './project';

/** Someone who has signed in. The id is their Keycloak id (`sub`). */
export interface UserSummary {
  id: string;
  /** Missing only for people who have not signed in since roles were introduced. */
  email?: string;
  name: string;
}

export interface Member {
  user: UserSummary;
  role: ProjectRole;
}

/** The name to show for a member: their name, else their email, else their id. */
export function displayName(user: UserSummary): string {
  return user.name || user.email || user.id;
}
