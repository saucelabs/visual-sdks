# @saucelabs/visual-playwright

## 0.9.0

### Minor Changes

- 325f22d: Add the `buildFinishDelay` option: seconds to keep a build open after it's finished, so other runs with the same `customId` can still add snapshots. It requires a `customId`, and can also be set with `SAUCE_VISUAL_BUILD_FINISH_DELAY`. Nightwatch now creates its build with `SAUCE_VISUAL_CUSTOM_ID`. Playwright and Storybook now refuse to join a completed build.

### Patch Changes

- Updated dependencies [325f22d]
  - @saucelabs/visual@0.19.0

## 0.8.0

### Minor Changes

- 561fca4: add tags support

### Patch Changes

- Updated dependencies [561fca4]
  - @saucelabs/visual@0.18.0

## 0.7.1

### Patch Changes

- Updated dependencies [f55033a]
  - @saucelabs/visual@0.17.0

## 0.7.0

### Minor Changes

- 618fd95: Add auto viewport sizing option

## 0.6.0

### Minor Changes

- b3c6cfe: add baselineOverride support / tweak enum support

## 0.5.0

### Minor Changes

- d7d5b3a: add support for diffingOptions

## 0.4.0

### Minor Changes

- 3057be8: add diffing method sensitivity support

## 0.3.6

### Patch Changes

- Updated dependencies [f365dc1]
  - @saucelabs/visual@0.16.0

## 0.3.5

### Patch Changes

- Updated dependencies [fcd63ed]
  - @saucelabs/visual@0.15.0

## 0.3.4

### Patch Changes

- Updated dependencies [5b0f1a5]
  - @saucelabs/visual@0.14.0

## 0.3.3

### Patch Changes

- 559164d: Correct clipping and ignore regions when page is pre-scrolled

## 0.3.2

### Patch Changes

- Updated dependencies [2d4c4ca]
  - @saucelabs/visual@0.13.0

## 0.3.1

### Patch Changes

- Updated dependencies [d6f02a8]
  - @saucelabs/visual@0.12.0

## 0.2.0

### Minor Changes

- f797342: Unify result checking behavior into utility
  Add automatic retry mechanism to file uploads for timeouts

### Patch Changes

- Updated dependencies [f797342]
  - @saucelabs/visual@0.10.0

## 0.1.5

### Patch Changes

- 08db254: fix ignore region positioning when clipSelector is also present

## 0.1.4

### Patch Changes

- Updated dependencies [8572e1b]
  - @saucelabs/visual@0.9.0

## 0.1.3

### Patch Changes

- 5991881: Fill out statuses in sauceVisualResults for cypress
  Bump all dependencies to use new ignore region calculation system
- Updated dependencies [5991881]
  - @saucelabs/visual@0.8.3

## 0.1.2

### Patch Changes

- 40cf18e: Correct passing options to global setup

## 0.1.1

### Patch Changes

- ff9cdb2: Rebase Storybook integration onto Playwright
- Updated dependencies [ff9cdb2]
  - @saucelabs/visual@0.8.2

## 0.1.0

### Minor Changes

- 7b1c3cc: Add playwright support

### Patch Changes

- Updated dependencies [7b1c3cc]
  - @saucelabs/visual@0.8.1
