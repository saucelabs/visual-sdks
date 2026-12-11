# @saucelabs/nightwatch-sauce-visual-service

## 0.16.0

### Minor Changes

- 325f22d: Add the `buildFinishDelay` option: seconds to keep a build open after it's finished, so other runs with the same `customId` can still add snapshots. It requires a `customId`, and can also be set with `SAUCE_VISUAL_BUILD_FINISH_DELAY`. Nightwatch now creates its build with `SAUCE_VISUAL_CUSTOM_ID`. Playwright and Storybook now refuse to join a completed build.

### Patch Changes

- Updated dependencies [325f22d]
  - @saucelabs/visual@0.19.0

## 0.15.0

### Minor Changes

- 561fca4: add tags support

### Patch Changes

- Updated dependencies [561fca4]
  - @saucelabs/visual@0.18.0

## 0.14.1

### Patch Changes

- Updated dependencies [f55033a]
  - @saucelabs/visual@0.17.0

## 0.14.0

### Minor Changes

- 3057be8: add diffing method sensitivity support

## 0.13.1

### Patch Changes

- Updated dependencies [f365dc1]
  - @saucelabs/visual@0.16.0

## 0.13.0

### Minor Changes

- fcd63ed: fix hover effect for web full page screenshot

### Patch Changes

- Updated dependencies [fcd63ed]
  - @saucelabs/visual@0.15.0

## 0.12.0

### Minor Changes

- 5b0f1a5: add hideScrollBars feature for regular snapshots

### Patch Changes

- Updated dependencies [5b0f1a5]
  - @saucelabs/visual@0.14.0

## 0.11.1

### Patch Changes

- Updated dependencies [2d4c4ca]
  - @saucelabs/visual@0.13.0

## 0.11.0

### Minor Changes

- d6f02a8: Added control over scrolling to the top before and after capturing a native full-page screenshot.

### Patch Changes

- Updated dependencies [d6f02a8]
  - @saucelabs/visual@0.12.0

## 0.9.0

### Minor Changes

- 9070705: add support for ignore selectors in visual check

## 0.8.1

### Patch Changes

- Updated dependencies [f797342]
  - @saucelabs/visual@0.10.0

## 0.8.0

### Minor Changes

- 8572e1b: scrollElement native fps

### Patch Changes

- Updated dependencies [8572e1b]
  - @saucelabs/visual@0.9.0

## 0.7.2

### Patch Changes

- 5991881: Fill out statuses in sauceVisualResults for cypress
  Bump all dependencies to use new ignore region calculation system
- Updated dependencies [5991881]
  - @saucelabs/visual@0.8.3

## 0.7.1

### Patch Changes

- Updated dependencies [1399b9c]
  - @saucelabs/visual@0.8.0

## 0.7.0

### Minor Changes

- 4bafb87: Change default diffingMethod to BALANCED

### Patch Changes

- Updated dependencies [4bafb87]
  - @saucelabs/visual@0.7.0

## 0.6.2

### Patch Changes

- d6dd344: add clipElement support

## 0.6.1

### Patch Changes

- 312a7d7: Fix exported types
- Updated dependencies [312a7d7]
  - @saucelabs/visual@0.6.2

## 0.6.0

### Minor Changes

- 721d546: Refactor to TypeScript

## 0.5.2

### Patch Changes

- 926996f: Add Skip support for SAUCE_VISUAL_SKIP
- Updated dependencies [926996f]
  - @saucelabs/visual@0.6.1

## 0.5.1

### Patch Changes

- c94072c: Remove deprecated API calls webwebdriverSession and webdriverSessionFromArchive
- Updated dependencies [c94072c]
  - @saucelabs/visual@0.6.0

## 0.5.0

### Minor Changes

- 787387a: deprecate some full page options

### Patch Changes

- Updated dependencies [787387a]
  - @saucelabs/visual@0.5.0

## 0.4.0

### Minor Changes

- 0384c59: Bump minor after GH migration

### Patch Changes

- ed72709: migrate source to github
- Updated dependencies [ed72709]
- Updated dependencies [0384c59]
  - @saucelabs/visual@0.4.0
