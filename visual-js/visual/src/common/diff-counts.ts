import { DiffStatus } from '../graphql/__generated__/graphql.js';

/**
 * The per-status diff counts as returned by the aliased `diffCountExtended` fields on a build.
 */
export type DiffCounts = {
  approvedCount: number;
  equalCount: number;
  erroredCount: number;
  queuedCount: number;
  rejectedCount: number;
  unapprovedCount: number;
};

/**
 * Convert the aliased per-status counts of a build into a status summary. Asking the API to count
 * the diffs for us keeps the response a fixed size, no matter how many snapshots the build has.
 */
export const toStatusSummary = (
  counts: DiffCounts,
): Record<DiffStatus, number> => ({
  [DiffStatus.Approved]: counts.approvedCount,
  [DiffStatus.Equal]: counts.equalCount,
  [DiffStatus.Errored]: counts.erroredCount,
  [DiffStatus.Queued]: counts.queuedCount,
  [DiffStatus.Rejected]: counts.rejectedCount,
  [DiffStatus.Unapproved]: counts.unapprovedCount,
});

/**
 * The total number of diffs a build holds, across every status.
 */
export const totalDiffCount = (counts: DiffCounts): number =>
  Object.values(toStatusSummary(counts)).reduce((sum, n) => sum + n, 0);
