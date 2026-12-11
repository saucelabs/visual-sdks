# @saucelabs/cypress-visual-plugin

## 0.12.0

### Minor Changes

- 325f22d: Add the `buildFinishDelay` option: seconds to keep a build open after it's finished, so other runs with the same `customId` can still add snapshots. It requires a `customId`, and can also be set with `SAUCE_VISUAL_BUILD_FINISH_DELAY`. Nightwatch now creates its build with `SAUCE_VISUAL_CUSTOM_ID`. Playwright and Storybook now refuse to join a completed build.

### Patch Changes

- Updated dependencies [325f22d]
  - @saucelabs/visual@0.19.0

## 0.11.0

### Minor Changes

- 561fca4: add tags support

### Patch Changes

- Updated dependencies [561fca4]
  - @saucelabs/visual@0.18.0

## 0.10.3

### Patch Changes

- Updated dependencies [f55033a]
  - @saucelabs/visual@0.17.0

## 0.10.2

### Patch Changes

- 7a5eb70: add baselineOverride support

## 0.10.1

### Patch Changes

- 421ff53: bump cypress versions

## 0.10.0

### Minor Changes

- 5e17ced: pass diffingOptions to visual api

## 0.9.0

### Minor Changes

- 3057be8: add diffing method sensitivity support

## 0.8.5

### Patch Changes

- Updated dependencies [f365dc1]
  - @saucelabs/visual@0.16.0

## 0.8.4

### Patch Changes

- Updated dependencies [fcd63ed]
  - @saucelabs/visual@0.15.0

## 0.8.3

### Patch Changes

- Updated dependencies [5b0f1a5]
  - @saucelabs/visual@0.14.0

## 0.8.2

### Patch Changes

- Updated dependencies [2d4c4ca]
  - @saucelabs/visual@0.13.0

## 0.8.1

### Patch Changes

- Updated dependencies [d6f02a8]
  - @saucelabs/visual@0.12.0

## 0.7.0

### Minor Changes

- f797342: Unify result checking behavior into utility
  Add automatic retry mechanism to file uploads for timeouts

### Patch Changes

- Updated dependencies [f797342]
  - @saucelabs/visual@0.10.0

## 0.6.6

### Patch Changes

- 704c8a3: update types, fix devdep

## 0.6.5

### Patch Changes

- Updated dependencies [8572e1b]
  - @saucelabs/visual@0.9.0

## 0.6.4

### Patch Changes

- 4d79c86: fix ignore regions for multiple elements

## 0.6.3

### Patch Changes

- 5991881: Fill out statuses in sauceVisualResults for cypress
  Bump all dependencies to use new ignore region calculation system
- Updated dependencies [5991881]
  - @saucelabs/visual@0.8.3

## 0.6.2

### Patch Changes

- Updated dependencies [1399b9c]
  - @saucelabs/visual@0.8.0

## 0.6.1

### Patch Changes

- 8a64e27: Update / regen types + update Cypress snapshot upload behavior
- Updated dependencies [8a64e27]
  - @saucelabs/visual@0.7.3

## 0.6.0

### Minor Changes

- 4bafb87: Change default diffingMethod to BALANCED

### Patch Changes

- Updated dependencies [4bafb87]
  - @saucelabs/visual@0.7.0

## 0.5.4

### Patch Changes

- f15ec66: Type UUID codegen, add return type from sauceVisualCheck
- Updated dependencies [f15ec66]
  - @saucelabs/visual@0.6.3

## 0.5.3

### Patch Changes

- b9e5b02: Fix external build handling

## 0.5.2

### Patch Changes

- c94072c: Remove deprecated API calls webwebdriverSession and webdriverSessionFromArchive
- Updated dependencies [c94072c]
  - @saucelabs/visual@0.6.0

## 0.5.1

### Patch Changes

- bc6d89d: Let backend handle device pixel ratio in cypress

## 0.5.0

### Minor Changes

- f7c7163: Add support for Selective Region in Cypress

## 0.4.1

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
