# Sprich branch decisions

This is a historical snapshot from 20 December 2026. Branch names and counts refer to the remote before cleanup, with [main at 20be03c](https://github.com/mariusschober/sprich/tree/20be03c74a3fac6c108c74c171a3216f49a17601) as the comparison point. All nine tips were restored into a separate repository from a complete Git bundle and verified before cleanup.

| Branch | Tip | Unique vs main | Disposition |
|---|---|---:|---|
| main | 20be03c | — | Keep as the default. It predates the Canary Automatic transition. |
| release-1.0-prep | d389be2 | 54 | [PR #2](https://github.com/mariusschober/sprich/pull/2) is mergeable and its host gate passed. Main has no unique commits against this head. RC21 and RC22 build on this line. Preserve its history in main and retire the branch after merge. |
| agent/sprich-integrity-sprint | 830cec5 | 33 | Safe to delete while PR #2 is retained. Every commit is an ancestor of d389be2, which adds 21 more. |
| security/2026-10-22 | 75e39f0 | 5 | No separate merge. Four code patches have matching patch IDs on improve/2026-10-22. Those changes are adapted here. The backup preserves the remaining handover. |
| improve/2026-10-22 | 713be7b | 32 | Archive for selective follow-up. RC21 ports key health and cleanup, screen protection, vocabulary search, corruption handling, picker continuity and language memory. Setup, model readiness, audio-path work and accessibility were adapted to the new pipeline. Do not merge the retired FastConformer assumptions. |
| audit/transcription-reliability | 40c291b | 23 | Close [draft PR #1](https://github.com/mariusschober/sprich/pull/1) as superseded. It is 86 commits behind main and predates the current queue, field safeguards and Automatic pipeline. Its explicit-language-only direction conflicts with Automatic. Archive before deletion. |
| codex/senior-production-review | b75d661 | 3 | Retire after archiving any needed CI evidence. The net change is a temporary workflow, with no production code. |
| codex/sprich-checkpoint-1 | 3ea8ff1 | 12 | Archive before deletion. The workflow and nine transport chunks contain a seven-patch series. The decoded checksum matched the workflow. None of the seven patch IDs matched the subsequent release history exactly. Later implementations address overlapping issues. Do not run that old workflow or merge the transport branch. |
| backup-main-noapk | 6d0031c | 4 | Independent root with no common ancestor. Preserve in the verified backup. Never merge unrelated histories for cleanup. |

## Deferred experiments

The October branch contains work outside the current release scope. The original commits are preserved for review, without incorporating legacy recognizer assumptions into the release line.

| Experiment | Commit | Check before adopting |
| --- | --- | --- |
| Vocabulary import and export | `6a3cd76` | Define conflict resolution, retention and handling of sensitive words. |
| Model storage controls | `2e8e27e` | Prevent removing the shared Canary recognizer while another mode depends on it. |
| Language chip | `43877b0`, `66c4a8a` | Test small screens, large text and simultaneous Undo and Correct controls. |
| Spoken sentence deletion | `b2072c1` | Prove the exact owned span and reject ambiguous edits before enabling this command. |

The old debug-localhost exception is unnecessary for public distribution. Never run the obsolete transport workflow to recover archived changes.
