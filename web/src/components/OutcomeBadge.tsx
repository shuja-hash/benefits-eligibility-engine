import { OUTCOME_LABELS, type Outcome } from '../types'

export function OutcomeBadge({ outcome }: { outcome: Outcome }) {
  return <span className={`badge badge-${outcome.toLowerCase()}`}>{OUTCOME_LABELS[outcome]}</span>
}
