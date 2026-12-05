import { useCallback, useEffect, useState } from 'react'
import { createDetermination, listRecent } from './api'
import { DeterminationForm } from './components/DeterminationForm'
import { RecentTable } from './components/RecentTable'
import { ResultCard } from './components/ResultCard'
import type { Determination, DeterminationRequest } from './types'

export default function App() {
  const [result, setResult] = useState<Determination | null>(null)
  const [recent, setRecent] = useState<Determination[]>([])
  const [error, setError] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)

  const refresh = useCallback(async () => {
    try {
      setRecent(await listRecent())
    } catch (e) {
      setError(`Could not reach the API: ${(e as Error).message}`)
    }
  }, [])

  useEffect(() => {
    void refresh()
  }, [refresh])

  const handleSubmit = async (request: DeterminationRequest) => {
    setBusy(true)
    setError(null)
    try {
      setResult(await createDetermination(request))
      await refresh()
    } catch (e) {
      setError((e as Error).message)
    } finally {
      setBusy(false)
    }
  }

  return (
    <div className="app">
      <header>
        <h1>Eligibility Engine</h1>
        <p>Medicaid community engagement rules · synthetic data only</p>
      </header>

      {error && <div className="error">{error}</div>}

      <main>
        <DeterminationForm onSubmit={handleSubmit} busy={busy} />
        <div className="side">
          {result ? (
            <ResultCard key={result.id} result={result} />
          ) : (
            <section className="panel result placeholder">
              <h2>Result</h2>
              <p>Fill in the applicant and run a determination.</p>
            </section>
          )}
          <RecentTable rows={recent} />
        </div>
      </main>
    </div>
  )
}
