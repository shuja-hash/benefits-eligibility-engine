import { useState, type FormEvent } from 'react'
import { EXEMPTIONS, type DeterminationRequest, type Exemption } from '../types'

interface Props {
  onSubmit: (request: DeterminationRequest) => Promise<void>
  busy: boolean
}

const toNumber = (value: string): number | undefined => (value.trim() === '' ? undefined : Number(value))

export function DeterminationForm({ onSubmit, busy }: Props) {
  const [age, setAge] = useState('30')
  const [inExpansionGroup, setInExpansionGroup] = useState(true)
  const [pregnant, setPregnant] = useState(false)
  const [onMedicare, setOnMedicare] = useState(false)
  const [noticeExpired, setNoticeExpired] = useState(false)
  const [exemptions, setExemptions] = useState<Exemption[]>([])
  const [workHours, setWorkHours] = useState('')
  const [communityHours, setCommunityHours] = useState('')
  const [programHours, setProgramHours] = useState('')
  const [student, setStudent] = useState(false)
  const [income, setIncome] = useState('')

  const toggleExemption = (value: Exemption) =>
    setExemptions((current) =>
      current.includes(value) ? current.filter((e) => e !== value) : [...current, value],
    )

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault()
    const hasActivity =
      [workHours, communityHours, programHours, income].some((v) => v.trim() !== '') || student

    await onSubmit({
      age: Number(age),
      inExpansionGroup,
      pregnant,
      onMedicare,
      exemptions,
      verificationNoticeExpired: noticeExpired,
      activity: hasActivity
        ? {
            workHours: toNumber(workHours),
            communityServiceHours: toNumber(communityHours),
            workProgramHours: toNumber(programHours),
            halfTimeStudent: student,
            monthlyIncome: toNumber(income),
          }
        : undefined,
    })
  }

  return (
    <form className="panel form" onSubmit={handleSubmit}>
      <h2>New determination</h2>

      <fieldset>
        <legend>Applicant</legend>
        <label className="field">
          <span>Age</span>
          <input type="number" min={0} max={130} required value={age} onChange={(e) => setAge(e.target.value)} />
        </label>
        <div className="checks">
          <label><input type="checkbox" checked={inExpansionGroup} onChange={(e) => setInExpansionGroup(e.target.checked)} /> In adult expansion group</label>
          <label><input type="checkbox" checked={pregnant} onChange={(e) => setPregnant(e.target.checked)} /> Pregnant</label>
          <label><input type="checkbox" checked={onMedicare} onChange={(e) => setOnMedicare(e.target.checked)} /> Enrolled in Medicare</label>
        </div>
      </fieldset>

      <fieldset>
        <legend>Exemptions</legend>
        <div className="checks two-col">
          {EXEMPTIONS.map((ex) => (
            <label key={ex.value}>
              <input type="checkbox" checked={exemptions.includes(ex.value)} onChange={() => toggleExemption(ex.value)} />{' '}
              {ex.label}
            </label>
          ))}
        </div>
      </fieldset>

      <fieldset>
        <legend>Monthly activity <small>(leave blank if not reported)</small></legend>
        <div className="grid3">
          <label className="field"><span>Work hours</span><input type="number" min={0} value={workHours} onChange={(e) => setWorkHours(e.target.value)} /></label>
          <label className="field"><span>Community service</span><input type="number" min={0} value={communityHours} onChange={(e) => setCommunityHours(e.target.value)} /></label>
          <label className="field"><span>Work program</span><input type="number" min={0} value={programHours} onChange={(e) => setProgramHours(e.target.value)} /></label>
        </div>
        <div className="grid3">
          <label className="field"><span>Monthly income ($)</span><input type="number" min={0} step="0.01" value={income} onChange={(e) => setIncome(e.target.value)} /></label>
        </div>
        <div className="checks">
          <label><input type="checkbox" checked={student} onChange={(e) => setStudent(e.target.checked)} /> Enrolled at least half time</label>
          <label><input type="checkbox" checked={noticeExpired} onChange={(e) => setNoticeExpired(e.target.checked)} /> 30-day notice period has expired</label>
        </div>
      </fieldset>

      <button type="submit" disabled={busy}>{busy ? 'Evaluating…' : 'Run determination'}</button>
    </form>
  )
}
