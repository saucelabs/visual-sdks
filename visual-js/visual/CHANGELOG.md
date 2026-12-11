# @saucelabs/visual

## 0.19.0

### Minor Changes

- 325f22d: Add the `buildFinishDelay` option: seconds to keep a build open after it's finished, so other runs with the same `customId` can still add snapshots. It requires a `customId`, and can also be set with `SAUCE_VISUAL_BUILD_FINISH_DELAY`. Nightwatch now creates its build with `SAUCE_VISUAL_CUSTOM_ID`. Playwright and Storybook now refuse to join a completed build.

## 0.18.0

### Minor Changes

- 561fca4: add tags support

## 0.17.0

### Minor Changes

- f55033a: Add the Asia region, `asia-south-2` (alias `asia`). WebdriverIO sessions on `ondemand.asia-south-2.saucelabs.com` now use it automatically.

## 0.16.0

### Minor Changes

- f365dc1: add tolerance settings support

## 0.15.0

### Minor Changes

- fcd63ed: fix hover effect for web full page screenshot

## 0.14.0

### Minor Changes

- 5b0f1a5: add hideScrollBars feature for regular snapshots

## 0.13.0

### Minor Changes

- 2d4c4ca: Expose URL when creating a build from CLI

## 0.12.0

### Minor Changes

- d6f02a8: Added control over scrolling to the top before and after capturing a native full-page screenshot.

## 0.10.2

### Patch Changes

- e7abe58: expose nativeClipSelector for full page config

## 0.10.1

### Patch Changes

- 7a88f8d: add ignore region selectors for appium native fullpage

## 0.10.0

### Minor Changes

- f797342: Unify result checking behavior into utility
  Add automatic retry mechanism to file uploads for timeouts

## 0.9.0

### Minor Changes

- 8572e1b: scrollElement native fps

## 0.8.3

### Patch Changes

- 5991881: Fill out statuses in sauceVisualResults for cypress
  Bump all dependencies to use new ignore region calculation system

## 0.8.2

### Patch Changes

- ff9cdb2: Rebase Storybook integration onto Playwright

## 0.8.1

### Patch Changes

- 7b1c3cc: Add playwright support

## 0.8.0

### Minor Changes

- 1399b9c: Debugging info when upload is reaching timeout

## 0.7.3

### Patch Changes

- 8a64e27: Update / regen types + update Cypress snapshot upload behavior

## 0.7.2

### Patch Changes

- 3f1e241: Enable merge baselines command

## 0.7.1

### Patch Changes

- d769340: Add command to merge baselines

## 0.7.0

### Minor Changes

- 4bafb87: Change default diffingMethod to BALANCED

## 0.6.6

### Patch Changes

- 58c9211: replace deprecated field in buildStatus query

## 0.6.5

### Patch Changes

- a1f4373: Update types

## 0.6.4

### Patch Changes

- c5c1ee6: Priotize custom id > build id when checking status

## 0.6.3

### Patch Changes

- f15ec66: Type UUID codegen, add return type from sauceVisualCheck

## 0.6.2

### Patch Changes

- 312a7d7: Add WebElement support for GraphQL API, update shared types

## 0.6.1

### Patch Changes

- 926996f: Add Skip support for SAUCE_VISUAL_SKIP

## 0.6.0

### Minor Changes

- c94072c: Remove deprecated API calls webwebdriverSession and webdriverSessionFromArchive

## 0.5.0

### Minor Changes

- 787387a: deprecate some full page options

## 0.4.0

### Minor Changes

- 0384c59: Bump minor after GH migration

### Patch Changes

- ed72709: migrate source to github

## 0.4.0

### Minor Changes

- move to github
