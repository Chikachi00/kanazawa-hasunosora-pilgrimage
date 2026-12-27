import { expect, test, type Page } from '@playwright/test';

/**
 * Intercept external map tiles, fonts, images, and Supabase calls so E2E tests
 * run deterministically offline without touching production Supabase.
 */
async function stubExternalNetwork(page: Page) {
  await page.route('**/*', (route) => {
    const url = route.request().url();
    if (
      url.startsWith('http://127.0.0.1:') ||
      url.startsWith('http://localhost:') ||
      url.startsWith('data:') ||
      url.startsWith('blob:')
    ) {
      return route.continue();
    }
    if (url.includes('supabase.co')) {
      return route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: '[]'
      });
    }
    return route.abort();
  });
}

test.describe('Hasutabi Mobile Web Smoke (390x844)', () => {
  test.use({ viewport: { width: 390, height: 844 }, hasTouch: true });

  test('4-Tab single-tap navigation & transit portal sheet stays above bottom nav', async ({ page }) => {
    await stubExternalNetwork(page);
    const pageErrors: string[] = [];
    page.on('pageerror', (err) => pageErrors.push(err.message));

    await page.goto('/');
    const nav = page.locator('nav[aria-label="主导航"]');
    await expect(nav).toBeVisible();

    // Expand bottom drawer first, then single-tap 交通 tab must activate immediately (regression for double-tap bug)
    await page.getByRole('button', { name: '展开列表' }).click();
    const transitBtn = nav.getByRole('button', { name: '交通' });
    await transitBtn.click();
    await expect(transitBtn).toHaveAttribute('aria-current', 'page');
    await expect(page.getByText('北陆交通')).toBeVisible();

    // Switch pass filter & segment
    await page.getByRole('button', { name: /JR 4日券/ }).click();
    await page.getByRole('button', { name: '金泽巴士' }).click();
    await expect(page.getByRole('heading', { name: '西日本 JR 巴士（金泽市内线）' })).toBeVisible();

    // Open "去哪怎么坐" bottom sheet and verify it portals above MobileBottomNav (z-[70] > z-30)
    await page.getByRole('button', { name: /去哪怎么坐/ }).click();
    const sheetTitle = page.getByText('推荐乘车方案');
    await expect(sheetTitle).toBeVisible();

    const isSheetAboveNav = await page.evaluate(() => {
      const navEl = document.querySelector('nav[aria-label="主导航"]');
      if (!navEl) return false;
      const rect = navEl.getBoundingClientRect();
      const hit = document.elementFromPoint(rect.left + rect.width / 2, rect.top + rect.height / 2);
      return hit !== null && !navEl.contains(hit);
    });
    expect(isSheetAboveNav).toBe(true);

    // Close sheet & open coverage map lightbox
    await page.getByRole('button', { name: '关闭', exact: true }).click();
    await expect(sheetTitle).toBeHidden();

    await page.getByRole('button', { name: /覆盖图/ }).click();
    await expect(page.getByAltText(/覆盖图|适用区域|北陆/)).toBeVisible();

    expect(pageErrors).toEqual([]);
  });

  test('search spot, single-tap open detail card, favorite & check-in, then view in Favorites tab', async ({ page }) => {
    await stubExternalNetwork(page);
    const pageErrors: string[] = [];
    page.on('pageerror', (err) => pageErrors.push(err.message));

    await page.goto('/');
    const nav = page.locator('nav[aria-label="主导航"]');
    await expect(nav).toBeVisible();

    // Search for 近江町市场
    const searchInput = page.getByLabel(/搜索巡礼/);
    await expect(searchInput).toBeVisible();
    await searchInput.fill('近江町');

    // Single click on matching spot opens detail card immediately
    const spotBtn = page.getByRole('button', { name: /近江町市场/ }).first();
    await expect(spotBtn).toBeVisible();
    await spotBtn.click();

    // Detail card dialog shows title, Google Maps place-page link, & action buttons
    const detailDialog = page.getByRole('dialog', { name: /近江町市场/ });
    await expect(detailDialog).toBeVisible();
    const gmapHref = await detailDialog.getByRole('link', { name: 'Google 地图导航' }).getAttribute('href');
    expect(gmapHref).toContain('/maps/search/');
    expect(gmapHref).not.toContain('?api=1&query=');

    // Favorite & check-in inside detail card
    await detailDialog.getByRole('button', { name: '收藏到想去清单' }).click();
    await detailDialog.getByRole('button', { name: '标记打卡' }).click();

    // Close detail card & switch to 收藏 tab
    await detailDialog.getByRole('button', { name: '关闭详情' }).click();
    const favoritesTab = nav.getByRole('button', { name: '收藏' });
    await favoritesTab.click();
    await expect(favoritesTab).toHaveAttribute('aria-current', 'page');
    await expect(page.getByText('近江町市场').first()).toBeVisible();

    expect(pageErrors).toEqual([]);
  });
});

test.describe('Hasutabi Desktop Web Smoke (1280x800)', () => {
  test.use({ viewport: { width: 1280, height: 800 } });

  test('loads spot catalog, filters via search, and opens detail card without runtime errors', async ({ page }) => {
    await stubExternalNetwork(page);
    const pageErrors: string[] = [];
    page.on('pageerror', (err) => pageErrors.push(err.message));

    await page.goto('/');

    // Desktop sidebar search input should be visible and 207+ spots loaded
    const searchInput = page.getByLabel(/搜索巡礼/);
    await expect(searchInput).toBeVisible();
    await searchInput.fill('兼六园');

    const spotCard = page.getByRole('button', { name: /兼六园/ }).first();
    await expect(spotCard).toBeVisible();
    await spotCard.click();

    await expect(page.getByRole('heading', { name: /兼六园/ })).toBeVisible();
    expect(pageErrors).toEqual([]);
  });
});
