export const ADR_STATUSES = ['PROPOSED', 'ACCEPTED', 'REJECTED', 'DEPRECATED', 'SUPERSEDED'] as const;

export type AdrStatus = (typeof ADR_STATUSES)[number];

export interface AdrInput {
  title: string;
  status: AdrStatus;
  /** ISO date, yyyy-mm-dd. */
  decidedOn: string;
  context: string;
  decision: string;
  consequences: string;
  /** Only with status SUPERSEDED. */
  supersededById: number | null;
}

export interface Adr extends AdrInput {
  id: number;
  projectId: number;
  number: number;
  createdAt: string;
  updatedAt: string;
}

export const ADR_LIMITS = { titleMax: 150 } as const;

export function adrLabel(adr: Pick<Adr, 'number'>): string {
  return `ADR-${String(adr.number).padStart(3, '0')}`;
}

export function statusLabel(status: AdrStatus): string {
  return status.charAt(0) + status.slice(1).toLowerCase();
}
