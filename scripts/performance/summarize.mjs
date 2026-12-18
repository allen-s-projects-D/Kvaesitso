#!/usr/bin/env node

import { appendFile, mkdir, readFile, readdir, writeFile } from "node:fs/promises";
import path from "node:path";

const args = process.argv.slice(2);
const reportRoots = args.slice(0, -2);
const jsonOutput = args.at(-2) || "benchmark-summary.json";
const markdownOutput = args.at(-1) || "benchmark-summary.md";

if (reportRoots.length === 0) {
  throw new Error("Usage: summarize.mjs <report-directory> [additional-report-directory ...] <json-output> <markdown-output>");
}

async function findBenchmarkReports(directory) {
  const results = [];
  let entries;
  try {
    entries = await readdir(directory, { withFileTypes: true });
  } catch (error) {
    if (error.code === "ENOENT") return results;
    throw error;
  }

  for (const entry of entries) {
    const absolutePath = path.join(directory, entry.name);
    if (entry.isDirectory()) {
      results.push(...await findBenchmarkReports(absolutePath));
    } else if (entry.isFile() && entry.name.endsWith("-benchmarkData.json")) {
      results.push(absolutePath);
    }
  }
  return results;
}

function finiteNumber(value) {
  const parsed = Number(value);
  return Number.isFinite(parsed) ? parsed : null;
}

function median(values) {
  const sorted = values.filter(Number.isFinite).sort((a, b) => a - b);
  if (sorted.length === 0) return null;
  const middle = Math.floor(sorted.length / 2);
  return sorted.length % 2 === 0
    ? (sorted[middle - 1] + sorted[middle]) / 2
    : sorted[middle];
}

function contextFor(report) {
  const context = report.context || {};
  const build = context.build || {};
  const version = build.version || {};
  const device = {
    brand: build.brand || "unknown",
    model: build.model || build.device || "unknown",
    device: build.device || "unknown",
    fingerprint: build.fingerprint || "unknown",
    sdk: version.sdk || "unknown",
    cpuCoreCount: context.cpuCoreCount || null,
    memTotalBytes: context.memTotalBytes || null,
  };
  const deviceKey = [
    device.brand,
    device.model,
    device.device,
    device.fingerprint,
    device.sdk,
    device.cpuCoreCount || "unknown",
    device.memTotalBytes || "unknown",
  ].join("|");
  return { device, deviceKey };
}

function collectRecords(report, sourceFile) {
  const identity = contextFor(report);
  const records = [];

  for (const benchmark of report.benchmarks || []) {
    for (const [metricName, metric] of Object.entries(benchmark.metrics || {})) {
      const runs = (metric.runs || []).map(finiteNumber).filter(value => value !== null);
      const value = finiteNumber(metric.median) ?? median(runs);
      if (value === null) continue;

      const className = benchmark.className || "unknown";
      const benchmarkName = benchmark.name || "unknown";
      const key = className + "#" + benchmarkName + "." + metricName;
      records.push({
        key,
        className,
        benchmarkName,
        metricName,
        median: value,
        minimum: finiteNumber(metric.minimum) ?? (runs.length ? Math.min(...runs) : value),
        maximum: finiteNumber(metric.maximum) ?? (runs.length ? Math.max(...runs) : value),
        samples: runs.length,
        unit: metricName.toLowerCase().includes("ns") ? "ns" : metricName.toLowerCase().endsWith("ms") ? "ms" : metricName.toLowerCase().includes("kb") ? "KB" : metricName.toLowerCase().includes("mah") ? "mAh" : metricName.toLowerCase().includes("mwh") ? "mWh" : metricName.toLowerCase().includes("mw") ? "mW" : "value",
        device: identity.device,
        deviceKey: identity.deviceKey,
        sourceFile: path.basename(sourceFile),
      });
    }
  }
  return records;
}

const reportFiles = (await Promise.all(reportRoots.map(findBenchmarkReports))).flat();
const parsedReports = [];
const records = [];
const errors = [];

for (const file of reportFiles) {
  try {
    const report = JSON.parse(await readFile(file, "utf8"));
    parsedReports.push({
      file: file,
      root: reportRoots.find(root => file.startsWith(root + path.sep)) || reportRoots[0],
      context: report.context || {},
      benchmarkCount: (report.benchmarks || []).length,
    });
    records.push(...collectRecords(report, file));
  } catch (error) {
    errors.push(path.relative(reportRoot, file) + ": " + error.message);
  }
}

const historyPath = process.env.HISTORY_FILE;
let history = [];
if (historyPath) {
  try {
    history = (await readFile(historyPath, "utf8"))
      .split(/\r?\n/)
      .filter(Boolean)
      .map(line => JSON.parse(line));
  } catch (error) {
    if (error.code !== "ENOENT") errors.push("history: " + error.message);
  }
}

const changes = records.map(record => {
  let previous = null;
  for (let index = history.length - 1; index >= 0; index--) {
    const match = (history[index].records || []).find(candidate =>
      candidate.key === record.key && candidate.deviceKey === record.deviceKey
    );
    if (match && Number.isFinite(match.median) && match.median > 0) {
      previous = match;
      break;
    }
  }

  const changePercent = previous
    ? ((record.median - previous.median) / previous.median) * 100
    : null;
  return {
    ...record,
    previousMedian: previous ? previous.median : null,
    changePercent,
    status: changePercent === null
      ? "no comparable baseline"
      : changePercent > 10
        ? "potential regression"
        : changePercent < -10
          ? "potential improvement"
          : "within 10%",
  };
});

const summary = {
  generatedAt: new Date().toISOString(),
  commit: process.env.PERFORMANCE_COMMIT || "local",
  runId: process.env.PERFORMANCE_RUN_ID || null,
  runAttempt: process.env.PERFORMANCE_RUN_ATTEMPT || null,
  event: process.env.PERFORMANCE_EVENT || "local",
  ref: process.env.PERFORMANCE_REF || "local",
  reportCount: parsedReports.length,
  metricCount: records.length,
  reports: parsedReports,
  records: changes,
  errors,
};

await mkdir(path.dirname(path.resolve(jsonOutput)), { recursive: true });
await writeFile(jsonOutput, JSON.stringify(summary, null, 2) + "\n");

const lines = [
  "# miLauncher performance report",
  "",
  "- Commit: " + summary.commit,
  "- Event: " + summary.event,
  "- Reports: " + summary.reportCount,
  "- Metrics: " + summary.metricCount,
  "",
  "| Benchmark | Metric | Device | Median | Previous | Change | Assessment |",
  "| --- | --- | --- | ---: | ---: | ---: | --- |",
];

for (const record of changes) {
  const current = record.median.toFixed(3) + " " + record.unit;
  const previous = record.previousMedian === null
    ? "—"
    : record.previousMedian.toFixed(3) + " " + record.unit;
  const change = record.changePercent === null
    ? "—"
    : (record.changePercent > 0 ? "+" : "") + record.changePercent.toFixed(1) + "%";
  lines.push(
    "| " + record.benchmarkName + " | " + record.metricName + " | " +
    record.device.model + " / API " + record.device.sdk + " | " +
    current + " | " + previous + " | " + change + " | " + record.status + " |",
  );
}

if (records.length === 0) {
  lines.push("| No benchmark metrics found | — | — | — | — | — | Inspect test output and traces |");
}
if (errors.length > 0) {
  lines.push("", "## Report parsing warnings", "", ...errors.map(error => "- " + error));
}
lines.push(
  "",
  "Changes over 10% are informational only. Compare matching device/build contexts and confirm suspected changes on a physical device.",
  "",
);
const markdown = lines.join("\n") + "\n";
await writeFile(markdownOutput, markdown);

if (process.env.GITHUB_STEP_SUMMARY) {
  await appendFile(process.env.GITHUB_STEP_SUMMARY, markdown);
}
if (process.env.GITHUB_OUTPUT) {
  await appendFile(
    process.env.GITHUB_OUTPUT,
    "has_metrics=" + (records.length > 0 ? "true" : "false") + "\n" +
    "report_count=" + parsedReports.length + "\n" +
    "metric_count=" + records.length + "\n",
  );
}

console.log("Parsed " + parsedReports.length + " benchmark report(s) and " + records.length + " metric(s).");
