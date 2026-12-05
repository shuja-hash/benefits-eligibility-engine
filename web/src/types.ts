export type Outcome =
  | 'NOT_SUBJECT'
  | 'EXEMPT'
  | 'COMPLIANT'
  | 'PENDING_VERIFICATION'
  | 'NON_COMPLIANT'

export const EXEMPTIONS = [
  { value: 'FORMER_FOSTER_YOUTH', label: 'Former foster youth' },
  { value: 'AMERICAN_INDIAN_ALASKA_NATIVE', label: 'American Indian / Alaska Native' },
  { value: 'PARENT_OR_CARETAKER', label: 'Parent or caretaker' },
  { value: 'DISABLED_VETERAN', label: 'Veteran, total disability' },
  { value: 'MEDICALLY_FRAIL', label: 'Medically frail' },
  { value: 'MEETS_TANF_OR_SNAP_WORK_REQUIREMENT', label: 'Meets TANF/SNAP work rule' },
  { value: 'IN_SUBSTANCE_USE_TREATMENT', label: 'In substance use treatment' },
  { value: 'INMATE', label: 'Inmate' },
  { value: 'POSTPARTUM', label: 'Postpartum' },
  { value: 'INPATIENT_OR_MEDICAL_TRAVEL', label: 'Inpatient / medical travel (hardship)' },
  { value: 'DISASTER_COUNTY', label: 'Disaster county (hardship)' },
  { value: 'HIGH_UNEMPLOYMENT_COUNTY', label: 'High unemployment county (hardship)' },
] as const

export type Exemption = (typeof EXEMPTIONS)[number]['value']

export interface ActivityRequest {
  workHours?: number
  communityServiceHours?: number
  workProgramHours?: number
  halfTimeStudent?: boolean
  monthlyIncome?: number
}

export interface DeterminationRequest {
  age: number
  inExpansionGroup: boolean
  pregnant: boolean
  onMedicare: boolean
  exemptions: Exemption[]
  activity?: ActivityRequest
  verificationNoticeExpired: boolean
}

export interface Determination {
  id: string
  caseNumber: string
  outcome: Outcome
  reason: string
  createdAt: string
}

export interface Notice {
  id: string
  determinationId: string
  noticeType: string
  respondBy: string
}

export const OUTCOME_LABELS: Record<Outcome, string> = {
  NOT_SUBJECT: 'Not subject',
  EXEMPT: 'Exempt',
  COMPLIANT: 'Compliant',
  PENDING_VERIFICATION: 'Pending verification',
  NON_COMPLIANT: 'Non-compliant',
}

export interface Explanation {
  explanation: string
  source: 'AI' | 'TEMPLATE'
  model: string | null
}
