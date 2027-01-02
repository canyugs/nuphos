// The service the backend asks whether a team may use a feature (NUPHOS_ENTITLEMENTS_URL):
// this one refuses, as for a team without a subscription, unless a scenario sets an answer.
import { createServer } from 'node:http'

import type { AddressInfo } from 'node:net'

/** What to answer instead, by path: `/teams/<teamId>/allowed/<feature>`. */
export const stubAnswers: Record<string, object | undefined> = {}

/** Starts it on a free port; the backend's environment to ask it. */
export async function startEntitlementsStub(): Promise<Record<string, string>> {
  const server = createServer((request, response) => {
    response.writeHead(200, { 'content-type': 'application/json' }).end(
      JSON.stringify(
        stubAnswers[request.url ?? ''] ?? {
          allowed: false,
          code: 'subscription_required',
          message: 'Voice input is included with a subscription.',
        },
      ),
    )
  })

  await new Promise<void>((done) => {
    server.listen(0, '127.0.0.1', done)
  })
  server.unref()

  return {
    NUPHOS_ENTITLEMENTS_URL: `http://127.0.0.1:${String((server.address() as AddressInfo).port)}`,
  }
}
