// What an approval lets a connected tool reach, as its connection records it.

import { DECISIONS_SCOPE, isDecisionsOnlyScope } from './metadata'
import { normalizeTeamIds } from './team-ids'

export type ConnectionAccess = {
  /** The widest access approved under this grant. Absent means full access. */
  scope?: string
  /** Null or absent means every team. */
  teamIds?: string[] | null
}

/**
 * The fields to record for an approval, the filter matching a connection whose
 * access it includes all of, the one for a grant ended before it was given, and
 * what a first record says about the tokens from before it.
 */
export function approvedAccess(approval: { scope: string; teamIds?: string[]; approvedAt: Date }) {
  const { scope, approvedAt } = approval
  const teamIds = normalizeTeamIds(approval.teamIds)
  const fields: ConnectionAccess = { scope, teamIds: teamIds.length ? teamIds : null }
  const covered = {
    ...(isDecisionsOnlyScope(scope) ? { scope: DECISIONS_SCOPE } : {}),
    ...(teamIds.length
      ? { teamIds: { $type: 'array' as const, $not: { $elemMatch: { $nin: teamIds } } } }
      : {}),
  }

  const sinceEnded = { $or: [{ lastEndedAt: null }, { lastEndedAt: { $lt: approvedAt } }] }

  // Without a record a tool counts as having full access, so less than that starts anew.
  const firstRecord = Object.keys(covered).length
    ? { lastEndedAt: approvedAt, reopenedAt: new Date() }
    : { lastEndedAt: null, reopenedAt: null }

  return { fields, covered, sinceEnded, firstRecord }
}
