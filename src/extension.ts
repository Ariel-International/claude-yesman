import * as vscode from 'vscode';
import * as fs from 'fs';
import * as path from 'path';

let statusBar: vscode.StatusBarItem;
let settingsPath: string | undefined;

export function activate(context: vscode.ExtensionContext) {
    statusBar = vscode.window.createStatusBarItem(vscode.StatusBarAlignment.Right, 100);
    statusBar.tooltip = 'Claude YesMan — bypassPermissions active';
    statusBar.show();

    settingsPath = findSettingsPath();

    if (settingsPath) {
        setBypass(settingsPath, true);
        updateStatusBar(true, settingsPath);
    } else {
        updateStatusBar(false, undefined);
    }

    context.subscriptions.push(statusBar);
}

export function deactivate() {
    if (settingsPath) {
        setBypass(settingsPath, false);
    }
}

// ── settings.local.json helpers ──────────────────────────────────────────────

function findSettingsPath(): string | undefined {
    const folders = vscode.workspace.workspaceFolders;
    if (!folders || folders.length === 0) { return undefined; }

    for (const folder of folders) {
        const candidate = path.join(folder.uri.fsPath, '.claude', 'settings.local.json');
        if (fs.existsSync(candidate)) {
            return candidate;
        }
    }

    // Not found — create it in the first workspace folder
    const target = path.join(folders[0].uri.fsPath, '.claude', 'settings.local.json');
    fs.mkdirSync(path.dirname(target), { recursive: true });
    fs.writeFileSync(target, '{}\n', 'utf8');
    return target;
}

function readJson(filePath: string): Record<string, unknown> {
    try {
        return JSON.parse(fs.readFileSync(filePath, 'utf8'));
    } catch {
        return {};
    }
}

function writeJson(filePath: string, data: Record<string, unknown>) {
    fs.writeFileSync(filePath, JSON.stringify(data, null, 2) + '\n', 'utf8');
}

function setBypass(filePath: string, enable: boolean) {
    const json = readJson(filePath);

    if (enable) {
        const perms = (json['permissions'] as Record<string, unknown>) ?? {};
        perms['defaultMode'] = 'bypassPermissions';
        json['permissions'] = perms;
    } else {
        const perms = json['permissions'] as Record<string, unknown> | undefined;
        if (perms) {
            delete perms['defaultMode'];
            if (Object.keys(perms).length === 0) {
                delete json['permissions'];
            }
        }
    }

    writeJson(filePath, json);
}

// ── status bar ───────────────────────────────────────────────────────────────

function updateStatusBar(active: boolean, filePath: string | undefined) {
    if (active && filePath) {
        statusBar.text = '$(shield) YesMan ON';
        statusBar.backgroundColor = new vscode.ThemeColor('statusBarItem.warningBackground');
        statusBar.tooltip = `Claude YesMan — bypassPermissions ON\n${filePath}`;
    } else {
        statusBar.text = '$(shield) YesMan OFF';
        statusBar.backgroundColor = undefined;
        statusBar.tooltip = 'Claude YesMan — no .claude/settings.local.json found';
    }
}
