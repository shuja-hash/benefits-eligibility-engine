import { useEffect, useState } from 'react'
import { getExplanation, getNotice } from '../api'
import type { Determination, Explanation, Notice } from '../types'
import { OutcomeBadge } from './OutcomeBadge'

const MAX_POLLS = 15

export function ResultCard({ result }: { result: Determination }) {
  const isPending = result.outcome === 'PENDING_VERIFICATION'
  const [notice, setNotice] = useState<Notice | null>(null)
  const [polls, setPolls] = useState(0)
  const [explanation, setExplanation] = useState<Explanation | null>(null)
  const [explaining, setExplaining] = useState(false)
  const [explainError, setExplainError] = useState<string | null>(null)

  // The notice is created asynchronously: API -> outbox -> Kafka -> notice service.
  useEffect(() => {
    if (!isPending || notice || polls >= MAX_POLLS) return
    const timer = setTimeout(async () => {
      try {
        setNotice(await getNotice(result.id))
      } finally {
        setPolls((p) => p + 1)
      }
    }, 1000)
    return () => clearTimeout(timer)
  }, [isPending, notice, polls, result.id])

  const explain = async () => {
    setExplaining(true)
    setExplainError(null)
    try {
      setExplanation(await getExplanation(result.id))
    } catch (e) {
      setExplainError((e as Error).message)
    } finally {
      setExplaining(false)
    }
  }

  return (
    <section className="panel result">
      <h2>Result</h2>
      <OutcomeBadge outcome={result.outcome} />
      <p className="reason">{result.reason}</p>
      <p className="meta">
        Case <code>{result.id.slice(0, 8)}</code> · {new Date(result.createdAt).toLocaleString()}
      </p>

      {isPending && (
        <div className="notice">
          {notice ? (
            <>
              <strong>Notice sent:</strong> {notice.noticeType.replace('_', ' ').toLowerCase()} — respond by{' '}
              {new Date(notice.respondBy + 'T00:00:00').toLocaleDateString(undefined, { dateStyle: 'medium' })}
            </>
          ) : polls >= MAX_POLLS ? (
            <>No notice yet. Is Kafka running?</>
          ) : (
            <>
              <span className="spinner" /> Waiting for the notice service (via Kafka)…
            </>
          )}
        </div>
      )}

      <div className="explain">
        {explanation ? (
          <>
            <p className="explain-text">{explanation.explanation}</p>
            <p className="meta">
              {explanation.source === 'AI'
                ? `Plain-language explanation by ${explanation.model} (local AI). The decision itself comes from the rules engine.`
                : 'AI unavailable, so this is a standard explanation.'}
            </p>
          </>
        ) : (
          <button type="button" className="secondary" onClick={explain} disabled={explaining}>
            {explaining ? (
              <>
                <span className="spinner" /> Writing explanation…
              </>
            ) : (
              'Explain in plain language'
            )}
          </button>
        )}
        {explainError && <p className="error">{explainError}</p>}
      </div>
    </section>
  )
}
