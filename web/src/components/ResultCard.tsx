import { useEffect, useState } from 'react'
import { getNotice } from '../api'
import type { Determination, Notice } from '../types'
import { OutcomeBadge } from './OutcomeBadge'

const MAX_POLLS = 15

export function ResultCard({ result }: { result: Determination }) {
  const isPending = result.outcome === 'PENDING_VERIFICATION'
  const [notice, setNotice] = useState<Notice | null>(null)
  const [polls, setPolls] = useState(0)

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
    </section>
  )
}
