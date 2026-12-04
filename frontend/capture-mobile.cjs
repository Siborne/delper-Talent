const { chromium } = require('playwright-core');
(async () => {
  const browser = await chromium.launch({ executablePath: 'C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe', headless: true });
  const page = await browser.newPage({ viewport: { width: 390, height: 844 }, deviceScaleFactor: 2 });
  await page.goto('http://localhost:5199/login', { waitUntil: 'networkidle' });
  await page.screenshot({ path: '../docs/screenshots/login-mobile.png', fullPage: true });
  await page.fill('input[placeholder="请输入账号"]', 'admin');
  await page.fill('input[placeholder="请输入密码"]', 'Admin123!');
  await page.getByRole('button', { name: '进入系统' }).click();
  await page.waitForURL('**/dashboard');
  await page.waitForTimeout(1200);
  await page.screenshot({ path: '../docs/screenshots/dashboard-mobile.png', fullPage: true });
  console.log('ok');
  await browser.close();
})().catch((e) => { console.error(e); process.exit(1); });
