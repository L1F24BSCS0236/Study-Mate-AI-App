import assert from "node:assert/strict";
import path from "node:path";
import { pathToFileURL } from "node:url";
import { chromium } from "playwright";

const base = pathToFileURL(path.resolve("docs/index.html")).href;
const browser = await chromium.launch({ channel: "chrome", headless: true, args: ["--no-sandbox"] });
const collected = [];
async function checkPage(label, width, height) {
  const page = await browser.newPage({ viewport: { width, height }, deviceScaleFactor: 1 });
  page.on("pageerror", err => collected.push(label + ": " + err.message));
  await page.goto(base, { waitUntil: "load" });
  assert.match(await page.title(), /Maarij Iqbal/);
  assert.equal(await page.locator(".project-card:visible").count(), 3);
  assert.equal(await page.locator("h1").count(), 1);

  await page.getByRole("button", { name: /Web/ }).click();
  assert.equal(await page.locator(".project-card:visible").count(), 1);
  await page.getByRole("button", { name: /All projects/ }).click();
  assert.equal(await page.locator(".project-card:visible").count(), 3);

  const initial = await page.locator("html").getAttribute("data-theme");
  await page.locator("#theme-button").click();
  const changed = await page.locator("html").getAttribute("data-theme");
  assert.notEqual(changed, initial);
  await page.locator("#theme-button").click();

  if (width <= 760) {
    await page.locator("#menu-button").click();
    assert.equal(await page.locator("#menu-button").getAttribute("aria-expanded"), "true");
    await page.locator("#navigation a[href='#projects']").click();
    assert.equal(await page.locator("#menu-button").getAttribute("aria-expanded"), "false");
  }
  const dimensions = await page.evaluate(() => ({ body: document.body.scrollWidth, viewport: document.documentElement.clientWidth }));
  assert.ok(dimensions.body <= dimensions.viewport + 1, label + " has horizontal overflow " + JSON.stringify(dimensions));
  await page.evaluate(() => window.scrollTo({ top: 0, behavior: "instant" }));
  await page.waitForTimeout(1100); // Let entrance transitions settle before visual QA.
  await page.screenshot({ path: "portfolio-" + label + ".png", fullPage: true });
  await page.close();
  console.log("PASS " + label + ": headings, project filters, theme, responsive width and screenshot");
}

try {
  await checkPage("desktop", 1440, 900);
  await checkPage("mobile", 390, 844);
  assert.deepEqual(collected, [], "Browser runtime errors: " + collected.join(" | "));
  console.log("All portfolio browser checks passed.");
} finally {
  await browser.close();
}
