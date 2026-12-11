# @saucelabs/wdio-sauce-visual-service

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

- bfd637e: WebdriverIO 9 support

  - Requires WebdriverIO 9. `webdriverio`, `@wdio/globals`, `@wdio/logger` and `@wdio/types` are now `peerDependencies` at `^9`, so the service uses the WebdriverIO already in your project rather than installing a second copy.
  - The supported Node range is now `^20.19.0 || ^22.12.0 || >=24.0.0`.
  - Elements may now be passed as the chainables `$()` and `$()` return — in `ignore`, `regions[].element`, `clipElement` and `fullPage.scrollElement` — and their `elementId` is resolved before the snapshot is sent. Awaited elements are still accepted too, so call sites passing either of those need no changes.
  - `ignore`, `regions[].element` and `clipElement` no longer accept an unawaited `Promise<WebdriverIO.Element>` or `Promise<WebdriverIO.Element[]>`. WebdriverIO 9 no longer converts a chainable into an element by awaiting it, so these options take a resolved element or the chainable itself: await the promise at the call site — `ignore: [await page.getBanner()]`, `clipElement: await $('#el').getElement()`. `fullPage.scrollElement` still accepts a promise.
  - Annotations in your own code may also need touching: WebdriverIO 9's `$()` is no longer a `Promise`, so `const el: Promise<WebdriverIO.Element> = $('#el')` stops compiling — type it as `ChainablePromiseElement`, or assign `await $('#el').getElement()`.
  - Dropped the unused `@wdio/utils` and `exponential-backoff` dependencies.

## 0.13.0

### Minor Changes

- f365dc1: add tolerance settings support

### Patch Changes

- Updated dependencies [f365dc1]
  - @saucelabs/visual@0.16.0

## 0.12.0

### Minor Changes

- fcd63ed: fix hover effect for web full page screenshot

### Patch Changes

- Updated dependencies [fcd63ed]
  - @saucelabs/visual@0.15.0

## 0.11.0

### Minor Changes

- 5b0f1a5: add hideScrollBars feature for regular snapshots

### Patch Changes

- Updated dependencies [5b0f1a5]
  - @saucelabs/visual@0.14.0

## 0.10.1

### Patch Changes

- Updated dependencies [2d4c4ca]
  - @saucelabs/visual@0.13.0

## 0.10.0

### Minor Changes

- d6f02a8: Added control over scrolling to the top before and after capturing a native full-page screenshot.

### Patch Changes

- Updated dependencies [d6f02a8]
  - @saucelabs/visual@0.12.0

## 0.8.2

### Patch Changes

- cef6b06: auto append custom id when creating build in wdio

## 0.8.1

### Patch Changes

- 7a88f8d: add ignore region selectors for appium native fullpage
- Updated dependencies [7a88f8d]
  - @saucelabs/visual@0.10.1

## 0.8.0

### Minor Changes

- f797342: Unify result checking behavior into utility
  Add automatic retry mechanism to file uploads for timeouts

### Patch Changes

- Updated dependencies [f797342]
  - @saucelabs/visual@0.10.0

## 0.7.0

### Minor Changes

- 8572e1b: scrollElement native fps

### Patch Changes

- Updated dependencies [8572e1b]
  - @saucelabs/visual@0.9.0

## 0.6.2

### Patch Changes

- 5991881: Fill out statuses in sauceVisualResults for cypress
  Bump all dependencies to use new ignore region calculation system
- Updated dependencies [5991881]
  - @saucelabs/visual@0.8.3

## 0.6.1

### Patch Changes

- Updated dependencies [1399b9c]
  - @saucelabs/visual@0.8.0

## 0.6.0

### Minor Changes

- 4bafb87: Change default diffingMethod to BALANCED

### Patch Changes

- Updated dependencies [4bafb87]
  - @saucelabs/visual@0.7.0

## 0.5.5

### Patch Changes

- 6a62a83: Add baseline override support

## 0.5.4

### Patch Changes

- 46841c8: Clip to element support for wdio

## 0.5.3

### Patch Changes

- f15ec66: Type UUID codegen, add return type from sauceVisualCheck
- Updated dependencies [f15ec66]
  - @saucelabs/visual@0.6.3

## 0.5.2

### Patch Changes

- 312a7d7: Add WebElement support for GraphQL API, update shared types
- Updated dependencies [312a7d7]
  - @saucelabs/visual@0.6.2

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
