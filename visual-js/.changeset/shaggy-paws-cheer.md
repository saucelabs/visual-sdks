---
"@saucelabs/nightwatch-sauce-visual-service": patch
"@saucelabs/visual-playwright": patch
"@saucelabs/visual-snapshots": patch
"@saucelabs/visual-storybook": patch
"@saucelabs/cypress-visual-plugin": patch
"@saucelabs/wdio-sauce-visual-service": patch
"@saucelabs/visual": minor
---

Update query function for checking diff statuses. Removes nested diffs in `build.diffs` queries in
favor of querying for statuses using status enums.
