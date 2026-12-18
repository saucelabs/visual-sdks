import { afterEach, describe, expect, jest, test } from '@jest/globals';
import {
  getEnvOpts,
  getFullPageConfig,
  getVisualResults,
  parseBuildFinishDelayEnv,
  parseRegionsForAPI,
  parseTags,
  validateBuildFinishDelay,
} from './utils';
import { DiffStatus, RegionIn } from './graphql/__generated__/graphql';
import { FullPageScreenshotOptions } from './types';
import { getApi, VisualConfig } from './common/api';

type MockElement = { elementId: string };

const configDelay: FullPageScreenshotOptions<MockElement> = {
  delayAfterScrollMs: 1500,
};

const configDelayBig: FullPageScreenshotOptions<MockElement> = {
  delayAfterScrollMs: 5000,
};

/**
 * Simple resolver to test basic string & region parsing.
 * @param itemPromise
 */
const resolveForTest = async (itemPromise: string | Promise<RegionIn>) => {
  const item = await itemPromise;
  if (typeof item === 'object') return [item];
  return [{ id: item }];
};

jest.mock('chalk', () => ({ default: jest.fn() }));

describe('utils', () => {
  describe('getFullPageConfig', () => {
    describe('returns undefined', () => {
      test('when main is true and local is false', async () => {
        expect(await getFullPageConfig(true, false)).toBeUndefined();
      });
      test('when main is false and local is false', async () => {
        expect(await getFullPageConfig(false, false)).toBeUndefined();
      });
      test('when main is false and local is false', async () => {
        expect(await getFullPageConfig(false, false)).toBeUndefined();
      });
      test('when main is object and local is false', async () => {
        expect(await getFullPageConfig(configDelay, false)).toBeUndefined();
      });
      test('when main is undefined and local is false', async () => {
        expect(await getFullPageConfig(undefined, false)).toBeUndefined();
      });
      test('when main is undefined and local is undefined', async () => {
        expect(await getFullPageConfig(undefined, undefined)).toBeUndefined();
      });
      test('when main is false and local is undefined', async () => {
        expect(await getFullPageConfig(false, undefined)).toBeUndefined();
      });
    });
    describe('returns empty config', () => {
      test('when main is true and local is true', async () => {
        expect(await getFullPageConfig(true, undefined)).toEqual({});
      });
      test('when main is false and local is true', async () => {
        expect(await getFullPageConfig(true, undefined)).toEqual({});
      });
      test('when main is undefined and local is true', async () => {
        expect(await getFullPageConfig(true, undefined)).toEqual({});
      });
      test('when main is true and local is undefined', async () => {
        expect(await getFullPageConfig(true, undefined)).toEqual({});
      });
    });
    describe('returns config', () => {
      test('when main is config and local is true', async () => {
        expect(await getFullPageConfig(configDelay, true)).toEqual(configDelay);
      });
      test('when main is true and local is config', async () => {
        expect(await getFullPageConfig(true, configDelay)).toEqual(configDelay);
      });
      test('when main is false and local is config', async () => {
        expect(await getFullPageConfig(true, configDelay)).toEqual(configDelay);
      });
      test('when main is config and local is config', async () => {
        expect(await getFullPageConfig(configDelay, configDelay)).toEqual(
          configDelay,
        );
      });
      test('and local overwrites main config', async () => {
        expect(await getFullPageConfig(configDelay, configDelayBig)).toEqual(
          configDelayBig,
        );
      });
      test('with merged local and main config', async () => {
        const main = { delayAfterScrollMs: 500 };
        const local = { disableCSSAnimation: false };
        expect(await getFullPageConfig(main, local)).toEqual({
          ...main,
          ...local,
        });
      });
      test('with scrollElement when scrollElement is a promise', async () => {
        const elementId = 'elementId';
        const main = {};
        const local = {
          scrollElement: Promise.resolve({ elementId: elementId }),
        };
        expect(
          await getFullPageConfig(main, local, (el) => el.elementId),
        ).toEqual({
          scrollElement: elementId,
        });
      });
      test('with scrollElement when scrollElement is an object', async () => {
        const elementId = 'elementId';
        const main = { scrollElement: { elementId: elementId } };
        const local = {};
        expect(
          await getFullPageConfig(main, local, (el) => el.elementId),
        ).toEqual({
          scrollElement: elementId,
        });
      });
    });
  });
  describe('parseRegionsForAPI', () => {
    test('parsing string values by the resolver', async () => {
      const result = await parseRegionsForAPI(['test'], resolveForTest);
      expect(result.ignoreRegions).toHaveLength(0);
      expect(result.ignoreElements).toEqual([
        {
          id: 'test',
        },
      ]);
    });

    test('parsing region type values by the resolver', async () => {
      const result = await parseRegionsForAPI<string | RegionIn>(
        [
          {
            element: '1',
            enableOnly: ['content'],
          },
          {
            element: '2',
            disableOnly: ['content'],
          },
          {
            element: { x: 1, y: 1, height: 100, width: 100 },
            disableOnly: ['content'],
          },
        ],
        resolveForTest,
      );
      // Expect our results to be consistent when parsing values
      expect(result.ignoreElements[0]).toMatchSnapshot();
      expect(result.ignoreElements[1]).toMatchSnapshot();
      expect(result.ignoreRegions[0]).toMatchSnapshot();
    });
  });

  describe('getVisualResults', () => {
    const config: VisualConfig = { region: 'us', user: 'u', key: 'k' };
    const api = getApi(config);
    const diffsForTestResult = jest.spyOn(api, 'diffsForTestResult');

    test('Should throw an error if a build id is not present', async () => {
      diffsForTestResult.mockReset();
      diffsForTestResult.mockImplementation(() => {
        return Promise.resolve({ nodes: [] });
      });
      await expect(
        getVisualResults(api, {
          buildId: null,
          diffIds: [],
        }),
      ).rejects.toThrowError(
        'No Sauce Visual build present, cannot determine visual results.',
      );
    });

    test('Should return no unapproved diffs when there are no diffs at all', async () => {
      diffsForTestResult.mockReset();
      diffsForTestResult.mockImplementation(() => {
        return Promise.resolve({ nodes: [] });
      });
      const result = await getVisualResults(api, {
        buildId: '123',
        diffIds: [],
      });
      expect(result.UNAPPROVED).toEqual(0);
      expect(diffsForTestResult).not.toBeCalled();
    });

    test('Should return no unapproved diffs when there are only equal diffs', async () => {
      diffsForTestResult.mockReset();
      diffsForTestResult.mockImplementationOnce(() => {
        return Promise.resolve({
          nodes: [
            { id: '1', status: DiffStatus.Approved },
            { id: '2', status: DiffStatus.Approved },
          ],
        });
      });
      const result = await getVisualResults(api, {
        buildId: '123',
        diffIds: ['1', '2'],
      });
      expect(result.APPROVED).toEqual(2);
      expect(diffsForTestResult).toBeCalledWith({
        input: '123',
        diffIds: ['1', '2'],
      });
    });

    test('Should return unapproved diffs when there are unapproved diffs', async () => {
      diffsForTestResult.mockReset();
      diffsForTestResult
        .mockImplementationOnce(() => {
          return Promise.resolve({
            nodes: [{ id: '1', status: DiffStatus.Queued }],
          });
        })
        .mockImplementationOnce(() => {
          return Promise.resolve({
            nodes: [{ id: '1', status: DiffStatus.Unapproved }],
          });
        });
      const result = await getVisualResults(api, {
        buildId: '123',
        diffIds: ['1', '2'],
      });
      expect(result.UNAPPROVED).toEqual(1);
    });
  });
  describe('validateBuildFinishDelay', () => {
    test.each([undefined, null, 0, Number.NaN])(
      'returns undefined when unset (%p)',
      (delay) => {
        expect(validateBuildFinishDelay(delay, null)).toBeUndefined();
      },
    );

    test.each([1, 30, 600])('returns a valid delay of %p seconds', (delay) => {
      expect(validateBuildFinishDelay(delay, 'my-custom-id')).toEqual(delay);
    });

    test.each([-1, 1.5, Number.POSITIVE_INFINITY])('rejects %p', (delay) => {
      expect(() => validateBuildFinishDelay(delay, 'my-custom-id')).toThrow(
        'buildFinishDelay must be a non-negative whole number of seconds',
      );
    });

    test.each([undefined, null, '', '  '])(
      'requires a customId (%p)',
      (customId) => {
        expect(() => validateBuildFinishDelay(30, customId)).toThrow(
          'buildFinishDelay requires a customId',
        );
      },
    );
  });
  describe('parseTags', () => {
    test.each([undefined, null, '', ' ', ',', ' , ,'])(
      'returns null for empty input %p',
      (input) => {
        expect(parseTags(input)).toBeNull();
      },
    );

    test('returns a single tag', () => {
      expect(parseTags('smoke')).toEqual(['smoke']);
    });

    test('splits on commas', () => {
      expect(parseTags('smoke,regression,nightly')).toEqual([
        'smoke',
        'regression',
        'nightly',
      ]);
    });

    test('trims whitespace and drops empty entries', () => {
      expect(parseTags(' smoke , ,regression,, nightly ')).toEqual([
        'smoke',
        'regression',
        'nightly',
      ]);
    });

    test('preserves inner whitespace', () => {
      expect(parseTags('release candidate,smoke')).toEqual([
        'release candidate',
        'smoke',
      ]);
    });
  });

  describe('parseBuildFinishDelayEnv', () => {
    test.each([undefined, '', '  '])('returns null for %p', (value) => {
      expect(parseBuildFinishDelayEnv(value)).toBeNull();
    });

    test.each([
      ['0', 0],
      ['30', 30],
      [' 600 ', 600],
      ['1.5', 1.5],
      ['-1', -1],
    ])('parses %p as %p', (value, expected) => {
      expect(parseBuildFinishDelayEnv(value)).toBe(expected);
    });

    test('rejects a value that is not a number', () => {
      expect(() => parseBuildFinishDelayEnv('30s')).toThrow(
        'SAUCE_VISUAL_BUILD_FINISH_DELAY must be a whole number of seconds, got "30s".',
      );
    });
  });

  describe('getEnvOpts', () => {
    const key = 'SAUCE_VISUAL_BUILD_FINISH_DELAY';
    const original = process.env[key];
    afterEach(() => {
      if (original === undefined) delete process.env[key];
      else process.env[key] = original;
    });

    test('reads buildFinishDelay from SAUCE_VISUAL_BUILD_FINISH_DELAY', () => {
      process.env[key] = '45';
      expect(getEnvOpts().buildFinishDelay).toBe(45);
    });

    test('leaves buildFinishDelay null when the env is unset', () => {
      delete process.env[key];
      expect(getEnvOpts().buildFinishDelay).toBeNull();
    });
  });
});
