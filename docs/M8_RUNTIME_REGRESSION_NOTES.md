# M8 Runtime Regression Notes

## M7 bug

During M7 device validation, Dynamic Island teardown was validated as a shared-runtime risk area: stopping or destroying the Dynamic Island runtime must not clear `LiveActivityRuntimeHost.manager`, because StandBy and iShell diagnostics read the same manager instance.

The fixed behavior is:

- `IslandController.destroy()` may clear Dynamic Island local UI/controller state.
- `IslandController.destroy()` must not cancel or clear activities owned by `LiveActivityRuntimeHost.manager`.
- StandBy should open its `ActivityCards` page when shared live cards are available.

## Regression coverage

- `IslandControllerSharedRuntimeTest.destroyDoesNotClearSharedRuntimeLiveActivityManager` seeds the shared manager, destroys `IslandController`, and verifies the activity still appears in shared island state.
- `LiveActivityDiagnosticsAfterIslandTeardownTest.diagnosticsStillSeeSeededActivityAfterIslandControllerDestroy` seeds `ishell-demo-timer`, destroys `IslandController`, and verifies iShell diagnostics still report the active activity, island state, and StandBy cards.
- `StandByScreenPageSelectionTest.prefersActivityCardsPageWhenLiveCardsExist` locks the page-selection behavior that sends StandBy to `ActivityCards` when live cards are present.

No new runtime host, manager, store, model, permission, or product behavior was introduced for M8.
