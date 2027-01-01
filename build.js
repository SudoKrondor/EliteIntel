#!/usr/bin/env node
'use strict';

/**
 * build.js  generates static HTML from wiki/*.md and wiki/<locale>/*.md
 *
 * Run:  node build.js
 *
 * Outputs:
 *   ROOT/*.html               ← English (default)
 *   ROOT/<locale>/*.html      ← fr, es, de, uk, ru
 *   ROOT[/<locale>]/search-index.js   ← the Ctrl+K search, one per language
 *   sitemap.xml               ← all locales, with hreflang
 *   robots.txt
 *
 * Inputs per language (wiki/ for English, wiki/<locale>/ for the others):
 *   *.md        one page each
 *   _Nav.md     "key: value" lines: navigation, header and footer words
 *   _Home.md    "key: value" lines: every word of the home page (index.html)
 * A key a language has not translated yet falls back to English.
 *
 * Hand-written pages (APP_PAGES, English only): <folder>/_page.html is wrapped in the site's header,
 * footer and search and written to <folder>/index.html. GitHub Pages does not publish "_" files.
 *
 * Asset paths are relative so the site works when opened locally as files
 * as well as when served from GitHub Pages.
 *
 * marked.js is downloaded from CDN on first run, cached in .build-cache/.
 */

const fs    = require('fs');
const path  = require('path');
const https = require('https');
const vm    = require('vm');

/* ── config ──────────────────────────────────────────────── */

const DOMAIN     = 'https://www.elite-intel.org';
const ROOT       = __dirname;
const WIKI_DIR   = path.join(ROOT, 'wiki');
const CACHE_DIR  = path.join(ROOT, '.build-cache');
const MARKED_URL  = 'https://cdn.jsdelivr.net/npm/marked@15/marked.min.js';
const MARKED_FILE = path.join(CACHE_DIR, 'marked.min.js');
const OG_IMAGE    = `${DOMAIN}/images/v2/og-card.jpg`;
const SV_OG_IMAGE = `${DOMAIN}/images/v2/starvizion-card.jpg`;

// index.html comes from the _Home.md template (a Home.md, should one reappear, is ignored);
// _Sidebar/_Nav/_Home are data, not pages.
const SKIP = new Set(['_Sidebar', '_Nav', '_Home', 'Home']);

// Locale definitions  code matches wiki subdir and output subdir
// en has no subdir (lives at root)
const LOCALES = [
    { code: 'en', label: 'EN', name: 'English',    wikiDir: WIKI_DIR,                    outDir: ROOT,                    urlBase: `${DOMAIN}/`,     assetBase: '',   hreflang: 'en' },
    { code: 'fr', label: 'FR', name: 'Français',   wikiDir: path.join(WIKI_DIR, 'fr'),   outDir: path.join(ROOT, 'fr'),   urlBase: `${DOMAIN}/fr/`,  assetBase: '../', hreflang: 'fr' },
    { code: 'es', label: 'ES', name: 'Español',    wikiDir: path.join(WIKI_DIR, 'es'),   outDir: path.join(ROOT, 'es'),   urlBase: `${DOMAIN}/es/`,  assetBase: '../', hreflang: 'es' },
    { code: 'de', label: 'DE', name: 'Deutsch',    wikiDir: path.join(WIKI_DIR, 'de'),   outDir: path.join(ROOT, 'de'),   urlBase: `${DOMAIN}/de/`,  assetBase: '../', hreflang: 'de' },
    { code: 'uk', label: 'UK', name: 'Українська', wikiDir: path.join(WIKI_DIR, 'uk'),   outDir: path.join(ROOT, 'uk'),   urlBase: `${DOMAIN}/uk/`,  assetBase: '../', hreflang: 'uk' },
    { code: 'ru', label: 'RU', name: 'Русский',    wikiDir: path.join(WIKI_DIR, 'ru'),   outDir: path.join(ROOT, 'ru'),   urlBase: `${DOMAIN}/ru/`,  assetBase: '../', hreflang: 'ru' },
];

const LINKS = {
    download: 'https://github.com/SudoKrondor/EliteIntel/releases/latest',
    // Betas are pre-releases, which GitHub's /releases/latest does not show. Point it there from 1.0.
    sv_download: 'https://github.com/SudoKrondor/StarVizion/releases',
    matrix:   'https://app.element.io/#/room/#krondor:matrix.org',
    youtube:  'https://www.youtube.com/@SudoKrondor',
    fsc_youtube: 'https://www.youtube.com/@Hajdek-M8',
    github:   'https://github.com/SudoKrondor/EliteIntel',
    patreon:  'https://www.patreon.com/cw/SudoKrondor',
    donate:   'https://www.paypal.com/donate/?business=44LZZ6RDNK4AJ&no_recurring=0&item_name=Support+Elite+Intel+development+today+with+your+generous+donation%21&currency_code=USD',
};

/* ── site structure ──────────────────────────────────────────
   One list drives the sidebar, the header, breadcrumbs, previous/next and the
   search sections. Each section has a colour (see css/site.css .sec-*).
   A page entry is [slug] or [slug, 'sub']; { ext } entries are outside links. */

const SECTIONS = [
    { key: 'ei', title: () => 'Elite Intel', landing: 'Installation', pages: [
        ['Installation'], ['UI'],
        ['UI-Vega-Tab', 'sub'], ['UI-Commander-Tab', 'sub'], ['UI-Color-Themes', 'sub'], ['UI-Actions-Tab', 'sub'],
        ['UI-Bindings-Tab', 'sub'], ['UI-Settings-Tab', 'sub'], ['UI-Jukebox-Tab', 'sub'], ['UI-Stats-Tab', 'sub'],
        ['UI-HUD-Overlay', 'sub'], ['Mobile-HUD', 'sub'],
    ] },
    { key: 'fs', title: () => 'FrameShift Command', short: () => 'FrameShift', landing: 'FrameShift-Command', pages: [
        ['FrameShift-Command'],
        ['FrameShift-Guide-Getting-Started', 'sub'], ['FrameShift-Guide-Dashboard', 'sub'],
        ['FrameShift-Guide-System-Search', 'sub'], ['FrameShift-Guide-Materials-Engineering', 'sub'],
        ['FrameShift-Guide-Ships-Builds', 'sub'], ['FrameShift-Guide-Trade', 'sub'],
        ['FrameShift-Guide-Mining-Combat', 'sub'], ['FrameShift-Guide-Exploration', 'sub'],
        ['FrameShift-Guide-Navigation-Carrier', 'sub'], ['FrameShift-Guide-Powerplay', 'sub'],
        ['FrameShift-Guide-Tactical-HUD', 'sub'], ['FrameShift-Guide-Settings', 'sub'],
        { ext: LINKS.fsc_youtube, label: 'link_fsc_youtube' },
        ['FrameShift-Elite-Intel'],
        ['FrameShift-Voice-Control', 'sub'], ['FrameShift-HGE-Search', 'sub'],
        ['FrameShift-Ship-Builds', 'sub'], ['FrameShift-Engineering', 'sub'], ['FrameShift-Saved-Routes', 'sub'],
        ['FrameShift-Saved-Places', 'sub'],
    ] },
    { key: 'lab', title: nav => nav.section_lab, landing: 'installing-local-llms', pages: [
        ['installing-local-llms'], ['cloud-llm-options', 'sub'], ['LLM-Bridge', 'sub'],
        ['Install-LM-Studio-Linux', 'sub'], ['Install-LM-Studio-Windows', 'sub'], ['AMD-RX-7800XT-LLM-Setup', 'sub'],
        ['LM-Studio-Ubuntu-Server', 'sub'],
    ] },
    // Its landing page is the hand-written starvizion/_page.html, English only (see APP_PAGES).
    { key: 'sv', title: () => 'StarVizion', landing: 'starvizion/index.html', landingLocal: true, pages: [
        { ext: 'starvizion/index.html', label: 'link_starvizion', local: true },
        ['StarVizion-Getting-Started'], ['StarVizion-Library', 'sub'], ['StarVizion-On-Screen', 'sub'],
        ['StarVizion-First-Vizlet'], ['StarVizion-Editor', 'sub'], ['StarVizion-Controllers', 'sub'],
        ['StarVizion-Engrams', 'sub'], ['StarVizion-Synapses', 'sub'], ['StarVizion-Motion-Effects', 'sub'],
        ['StarVizion-Formulas', 'sub'], ['StarVizion-Live-Chat'],
        ['StarVizion-Sharing-Backups'], ['StarVizion-Troubleshooting'],
    ] },
    { key: 'how', title: nav => nav.section_howdoi, landing: 'General-Operation', pages: [
        ['General-Operation'], ['AllCommands'], ['Obscure-System-Commands'], ['Custom-Commands'],
        ['TradeRoutePlotting'], ['Search-galaxy-with-EliteIntel'], ['Discovery-Assistance'], ['Colonisation'],
        ['Navigation-Assistance'], ['Pirate-Massacre-Mission-Tracking'],
        { ext: 'test/index.html', label: 'link_academy_test', local: true },
    ] },
    { key: 'comm', title: nav => nav.section_community, landing: null, pages: [
        { ext: LINKS.matrix, label: 'link_matrix' }, ['Matrix-How-To', 'sub'],
        { ext: LINKS.youtube, label: 'link_youtube' }, { ext: LINKS.github, label: 'link_github' },
        ['Privacy'], ['Mobile-HUD-Privacy'], ['Contact'],
    ] },
];

// One build.js serves every branch, and a branch may not hold every page (the production
// site has no FrameShift Command or phone HUD pages until 2.0 ships). A page with no English
// .md drops out of the sidebar, footer and home page; a section left with no pages drops out too.
const HAS_PAGE = p => fs.existsSync(path.join(WIKI_DIR, `${p}.md`));
for (const s of SECTIONS) s.pages = s.pages.filter(p => !Array.isArray(p) || HAS_PAGE(p[0]));
for (let i = SECTIONS.length - 1; i >= 0; i--) if (!SECTIONS[i].pages.some(Array.isArray)) SECTIONS.splice(i, 1);

// Pages that exist but are not in the sidebar still need a section for colour and breadcrumbs.
const EXTRA_SECTION = { 'Customizing-your-AI': 'ei' };

const SECTION_OF = new Map();
for (const s of SECTIONS) for (const p of s.pages) if (Array.isArray(p)) SECTION_OF.set(p[0], s.key);
for (const [page, key] of Object.entries(EXTRA_SECTION)) SECTION_OF.set(page, key);

// Reading order for previous/next: every sidebar page, top to bottom.
const ORDER = SECTIONS.flatMap(s => s.pages.filter(Array.isArray).map(p => p[0]));

/* ── download helper ─────────────────────────────────────── */

function download(url, dest) {
    return new Promise((resolve, reject) => {
        const file = fs.createWriteStream(dest);
        https.get(url, res => {
            if (res.statusCode === 301 || res.statusCode === 302) {
                file.close(() => fs.unlinkSync(dest));
                download(res.headers.location, dest).then(resolve).catch(reject);
                return;
            }
            if (res.statusCode !== 200) {
                reject(new Error(`HTTP ${res.statusCode} fetching ${url}`));
                return;
            }
            res.pipe(file);
            file.on('finish', () => file.close(resolve));
        }).on('error', err => { try { fs.unlinkSync(dest); } catch (_) {} reject(err); });
    });
}

/* ── load marked via Node vm (no npm required) ───────────── */

async function loadMarked() {
    if (!fs.existsSync(CACHE_DIR)) fs.mkdirSync(CACHE_DIR, { recursive: true });
    if (!fs.existsSync(MARKED_FILE)) {
        process.stdout.write('Downloading marked.js … ');
        await download(MARKED_URL, MARKED_FILE);
        console.log('done');
    }
    const code = fs.readFileSync(MARKED_FILE, 'utf8');
    const exportsObj = {};
    const ctx = { module: { exports: exportsObj }, exports: exportsObj, globalThis: {} };
    vm.runInNewContext(code, ctx);
    const mod = ctx.module.exports;
    return typeof mod.marked === 'function' ? mod.marked : mod;
}

/* ── HTML escaping ───────────────────────────────────────── */

function esc(s) {
    return String(s).replace(/[&<>"']/g, c => (
        { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]
    ));
}

// Leading emoji in old nav labels ("🔒 Privacy Policy") clash with the HUD look; drop them.
function stripEmoji(s) {
    return String(s).replace(/^[\p{Extended_Pictographic}️‍\s]+/u, '');
}

// Tiny inline markup for _Home.md values: **strong**, *glow*, | line break. Everything else is escaped.
function inline(s) {
    return esc(s)
        .replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
        .replace(/\*(.+?)\*/g, '<span class="glow">$1</span>')
        .replace(/\s*\|\s*/g, '<br>');
}

/* ── markdown pre-processing ─────────────────────────────── */

const GITHUB_WIKI_RE = /https?:\/\/github\.com\/(?:SudoKrondor|stone-alex)\/EliteIntel\/wiki\/([^\s"')]+)/g;
const YT_TOKEN_RE    = /\[\[youtube:([A-Za-z0-9_-]+)\]\]/g;

// A video is a link to YouTube with its thumbnail until it is clicked: the page stays fast, YouTube
// sees nobody who did not press play, and without JavaScript the link still opens the video.
function ytFacade(id, label) {
    return `<a class="yt" href="https://www.youtube.com/watch?v=${id}" data-id="${id}" ` +
        `style="background-image:url('https://i.ytimg.com/vi/${id}/hqdefault.jpg')" aria-label="${esc(label)}">` +
        `<span class="play"><svg width="34" height="34" viewBox="0 0 24 24" fill="currentColor"><path d="M8 5v14l11-7z"/></svg></span></a>`;
}

function preprocessMd(md, nav) {
    md = md.replace(GITHUB_WIKI_RE, (_, page) => `${page}.html`);
    md = md.replace(YT_TOKEN_RE, (_, id) => `<div class="yt-embed">${ytFacade(id, nav.video_play)}</div>`);
    return md;
}

/* ── post-process rendered HTML ──────────────────────────── */

const BARE_HREF_RE = /href="([A-Za-z][A-Za-z0-9_-]*)(#[^"]*)?"/g;

function postprocessHtml(html, assetBase) {
    html = html.replace(BARE_HREF_RE, (_, slug, hash) => `href="${slug}.html${hash || ''}"`);
    if (assetBase) {
        html = html.replace(/(src|poster)="images\//g, `$1="${assetBase}images/`);
        html = html.replace(/href="themes\//g, `href="${assetBase}themes/`);
    }
    return html;
}

// A page can be written before its screenshots are taken. A picture that is not in images/ yet is left out
// of the page, and the build lists it at the end.
const missingImages = new Map();
function dropMissingImages(html, page) {
    return html.replace(/<p><img src="(images\/[^"]+)"[^>]*><\/p>\s*/g, (tag, src) => {
        if (fs.existsSync(path.join(ROOT, src))) return tag;
        missingImages.set(src, (missingImages.get(src) || new Set()).add(page));
        return '';
    });
}

// The same for a hand-written page, where a picture is a <figure> and its path starts with ../
function dropMissingFigures(html, page) {
    return html.replace(/[ \t]*<figure\b[^>]*>[\s\S]*?<\/figure>\n?/g, figure => {
        const src = figure.match(/<img [^>]*src="\.\.\/(images\/[^"]+)"/)?.[1];
        if (!src || fs.existsSync(path.join(ROOT, src))) return figure;
        missingImages.set(src, (missingImages.get(src) || new Set()).add(page));
        return '';
    });
}

// An images/x.mp4 beside images/x.png turns that picture into a silent looping clip, in every language. The .png is
// its still: shown until it plays, and to visitors who asked for less motion. js/site.js plays it while it is in view.
// A longer one that people want to pause, wind back or see full screen gets the player bar: ![alt](images/x.png "player")
// A tall one is kept from filling the screen with "narrow".
function playClips(html) {
    return html.replace(/<img src="((?:\.\.\/)?)(images\/[^"]+)\.png"([^>]*)>/g, (tag, up, src, rest) => {
        if (!fs.existsSync(path.join(ROOT, `${src}.mp4`))) return tag;
        const alt = rest.match(/alt="([^"]*)"/)?.[1] || '';
        const narrow = / title="narrow"/.test(rest) ? ' narrow' : '';
        const bar = / title="player"/.test(rest) ? ' controls' : '';
        return `<video class="clip${narrow}"${bar} src="${up}${src}.mp4" poster="${up}${src}.png" aria-label="${alt}" muted loop playsinline preload="none"></video>`;
    });
}

// GitHub-style heading ids, so links like UI-Bindings-Tab#alias-designer land on the heading.
function slugger() {
    const seen = new Map();
    return text => {
        let base = text.toLowerCase().trim()
            .replace(/[^\p{L}\p{N}\s_-]/gu, '')
            .replace(/\s/g, '-');
        if (!base) base = 'section';
        const n = seen.get(base) || 0;
        seen.set(base, n + 1);
        return n ? `${base}-${n}` : base;
    };
}

const stripTags = s => s.replace(/<[^>]+>/g, '').replace(/&amp;/g, '&').replace(/&#39;/g, "'").replace(/&quot;/g, '"').trim();

// Gives every h2/h3 an id and returns the list for the "On this page" panel and the search index.
function anchorHeadings(html) {
    const slug = slugger();
    const toc = [];
    html = html.replace(/<h([23])>([\s\S]*?)<\/h\1>/g, (_, level, inner) => {
        const text = stripTags(inner);
        const id = slug(text);
        toc.push({ level: +level, id, text });
        return `<h${level} id="${id}">${inner}<a class="anchor" href="#${id}" aria-hidden="true" tabindex="-1">#</a></h${level}>`;
    });
    return { html, toc };
}

// The page's title heading goes into the page header and the article starts after it. That is the
// first heading of the page when it is an h1, or an h2 for the few pages that start at level 2.
function takeH1(html) {
    const m = html.match(/<h([12])>([\s\S]*?)<\/h\1>/);
    if (!m) return { h1: null, html };
    return { h1: m[2], html: html.replace(m[0], '') };
}

/* ── metadata extraction ─────────────────────────────────── */

// First # or ## heading outside fenced code: a "# comment" in a shell block is not a title.
function extractTitle(md) {
    const prose = md.replace(/^```[\s\S]*?^```/gm, '');
    const m = prose.match(/^#{1,2} +(.+)$/m);
    if (!m) return '';
    return m[1]
        .replace(/!\[.*?\]\(.*?\)/g, '')
        .replace(/<[^>]+>/g, '')
        .replace(/\*\*/g, '')
        .trim();
}

function extractDescription(md) {
    for (const line of md.split('\n')) {
        const t = line.trim();
        if (!t || t.startsWith('#') || t.startsWith('!') || t.startsWith('---') ||
            t.startsWith('```') || t.startsWith('<') || t.startsWith('|') || t.startsWith('[[')) continue;
        const clean = t
            .replace(/\*\*(.+?)\*\*/g, '$1')
            .replace(/\*(.+?)\*/g, '$1')
            .replace(/\[(.+?)\]\(.+?\)/g, '$1')
            .replace(/<[^>]+>/g, '')
            .trim();
        if (clean.length > 30) return clean.slice(0, 160);
    }
    return 'Elite Intel: voice AI co-pilot for Elite Dangerous. Natural language commands, offline-capable, open source, on Linux and Windows.';
}

/* ── labels ──────────────────────────────────────────────── */

// English defaults  also the fallback for any key a locale's _Nav.md does not have
const DEFAULT_NAV = {
    section_lab:                       'LLM Lab',
    section_howdoi:                    'How Do I…?',
    section_community:                 'Community',
    link_matrix:                       'Matrix Chat ↗',
    link_youtube:                      'YouTube ↗',
    link_fsc_youtube:                  'Video Guides ↗',
    link_github:                       'GitHub ↗',
    link_patreon:                      'Patreon',
    link_donate:                       'Donate',
    'Matrix-How-To':                   'New to Matrix? Start here',
    link_privacy:                      'Privacy Policy',
    link_contact:                      'Contact Developer',
    link_academy_test:                 'Academy Test',
    Home:                              'Home',
    Installation:                      'Installation',
    UI:                                'User Interface',
    'UI-Vega-Tab':                     'Vega Tab',
    'UI-Commander-Tab':                'Commander Tab',
    'UI-Color-Themes':                 'Color Themes',
    'UI-Actions-Tab':                  'Actions Tab',
    'UI-Bindings-Tab':                 'BindForge Tab',
    'UI-Settings-Tab':                 'Services Tab',
    'UI-Jukebox-Tab':                  'Jukebox Tab',
    'UI-Stats-Tab':                    'Stats Tab',
    'UI-HUD-Overlay':                  'HUD Overlay',
    'Mobile-HUD':                      'Phone HUD App',
    'Mobile-HUD-Privacy':              'Phone HUD Privacy',
    'installing-local-llms':           'Choose your LLM',
    'cloud-llm-options':               'Cloud LLM',
    'LLM-Bridge':                      'LLM Bridge (experimental)',
    'Install-LM-Studio-Linux':         'LM Studio  Linux',
    'Install-LM-Studio-Windows':       'LM Studio  Windows',
    'AMD-RX-7800XT-LLM-Setup':         'AMD RX Series',
    'LM-Studio-Ubuntu-Server':         'Headless Ubuntu Server',
    'General-Operation':               'General Operation',
    'Custom-Commands':                 'Make Your Own Commands',
    TradeRoutePlotting:                'Trade & Profit',
    'Search-galaxy-with-EliteIntel':   'Search the Galaxy',
    'Discovery-Assistance':            'Discovery & ExoBiology',
    Colonisation:                      'Colonisation',
    'Navigation-Assistance':           'Navigation',
    'Pirate-Massacre-Mission-Tracking':'Pirate Missions',
    AllCommands:                       'All Commands & Queries',
    'Obscure-System-Commands':         'System Commands',
    'FrameShift-Command':              'About FrameShift Command',
    'FrameShift-Guide-Getting-Started':'Getting Started',
    'FrameShift-Guide-Dashboard':      'Dashboard',
    'FrameShift-Guide-System-Search':  'System Search & HGE Finder',
    'FrameShift-Guide-Materials-Engineering': 'Materials & Engineering',
    'FrameShift-Guide-Ships-Builds':   'Ships & Builds',
    'FrameShift-Guide-Trade':          'Trade & Market Alerts',
    'FrameShift-Guide-Mining-Combat':  'Mining & Combat',
    'FrameShift-Guide-Exploration':    'Explorer & Exobiology',
    'FrameShift-Guide-Navigation-Carrier': 'Route Planner & Carrier',
    'FrameShift-Guide-Powerplay':      'Powerplay',
    'FrameShift-Guide-Tactical-HUD':   'Tactical HUD',
    'FrameShift-Guide-Settings':       'Settings & Privacy',
    'FrameShift-Elite-Intel':          'With Elite Intel',
    'FrameShift-Voice-Control':        'Voice Control',
    'FrameShift-HGE-Search':           'HGE Search',
    'FrameShift-Ship-Builds':          'Build Parts',
    'FrameShift-Engineering':          'Build Engineering',
    'FrameShift-Saved-Routes':         'Saved Routes',
    'FrameShift-Saved-Places':         'Alerts & Powerplay',
    link_starvizion:                   'About StarVizion',
    'StarVizion-Getting-Started':      'Getting Started',
    'StarVizion-Library':              'Library & HoloFrames',
    'StarVizion-On-Screen':            'OBS, Games & VR',
    'StarVizion-First-Vizlet':         'Build Your First Vizlet',
    'StarVizion-Editor':               'The Editor',
    'StarVizion-Controllers':          'Controllers',
    'StarVizion-Engrams':              'Shapes, Text & Sound',
    'StarVizion-Synapses':             'Synapses',
    'StarVizion-Motion-Effects':       'Motion & Effects',
    'StarVizion-Formulas':             'Formulas',
    'StarVizion-Live-Chat':            'Chat & Alerts',
    'StarVizion-Sharing-Backups':      'Sharing, Backups & Settings',
    'StarVizion-Troubleshooting':      'Troubleshooting',
    Privacy:                           'Privacy Policy',
    Contact:                           'Contact Developer',

    // header, page chrome, footer
    download:                          'Download',
    download_for:                      'Download for {os}',
    search_button:                     'Search the docs',
    search_placeholder:                'Search pages and headings…',
    search_empty:                      'No match. Try fewer letters.',
    search_keys:                       '↑↓ move · ↵ open · esc close',
    nav_filter:                        'Filter pages',
    menu:                              'Menu',
    language:                          'Language',
    on_this_page:                      'On this page',
    previous:                          'Previous',
    next:                              'Next',
    copy:                              'Copy',
    copied:                            'Copied',
    video_play:                        'Play the video',
    footer_tagline:                    'Next-generation tools for Elite Dangerous. Built on Linux, made for every cockpit.',
    footer_legal:                      'Legal',
    footer_note:                       'Maintain manual control of critical ship systems at all times.',
};

function loadKeyValues(file) {
    return fs.existsSync(file) ? parseKeyValues(fs.readFileSync(file, 'utf8')) : {};
}

function parseKeyValues(text) {
    const out = {};
    for (const line of text.split('\n')) {
        const t = line.trim();
        if (!t || t.startsWith('#')) continue;
        const colon = t.indexOf(':');
        if (colon < 1) continue;
        const key = t.slice(0, colon).trim();
        const val = t.slice(colon + 1).trim();
        if (key && val) out[key] = val;
    }
    return out;
}

function loadNavLabels(wikiDir) {
    const own = loadKeyValues(path.join(wikiDir, '_Nav.md'));
    const labels = { ...DEFAULT_NAV, ...own };
    // Older _Nav.md files name the policy/contact pages link_privacy/link_contact.
    if (own.link_privacy && !own.Privacy) labels.Privacy = own.link_privacy;
    if (own.link_contact && !own.Contact) labels.Contact = own.link_contact;
    return labels;
}

// Which page slugs a wiki dir actually holds. Used so the locale switcher and hreflang tags
// only ever point at pages that exist - locales translate at their own pace.
function pageSetFor(wikiDir) {
    if (!fs.existsSync(wikiDir)) return new Set();
    const set = new Set(fs.readdirSync(wikiDir)
        .filter(f => f.endsWith('.md') && !SKIP.has(path.basename(f, '.md')))
        .map(f => path.basename(f, '.md')));
    // The home page comes from _Home.md (English is the fallback), so every locale has one.
    set.add('Home');
    return set;
}

// Build page-slug → title map from all .md files in a wiki dir
function buildTitleMap(wikiDir) {
    const map = {};
    if (!fs.existsSync(wikiDir)) return map;
    for (const f of fs.readdirSync(wikiDir)) {
        if (!f.endsWith('.md')) continue;
        const page = path.basename(f, '.md');
        const t    = extractTitle(fs.readFileSync(path.join(wikiDir, f), 'utf8'));
        if (t) map[page] = t;
    }
    return map;
}

/* ── per-locale context ──────────────────────────────────── */

// Everything a page template needs about its language, built once per locale.
// prefix: '../' for a page one folder below its language's root (the APP_PAGES).
function makeContext(locale, availability, prefix = '') {
    const nav        = loadNavLabels(locale.wikiDir);
    const titleMap   = buildTitleMap(locale.wikiDir);
    const enTitles   = buildTitleMap(WIKI_DIR);
    const localePages = availability.get(locale.code);
    const assetBase = prefix + locale.assetBase;
    const label = page => stripEmoji(nav[page] || titleMap[page] || enTitles[page] || page.replace(/-/g, ' '));
    // A page not yet translated for this locale falls back to the English (root) version,
    // so the nav degrades to "English page" instead of a 404 while translations catch up.
    const href = page => {
        const file = page === 'Home' ? 'index.html' : `${page}.html`;
        return prefix + (localePages.has(page) ? file : `${locale.assetBase}${file}`);
    };
    const secTitle = s => stripEmoji(s.title(nav));
    // Where a section's name leads: its landing page, or the home page's community part for the one without.
    const secLanding = s => !s.landing ? `${href('Home')}#community`
        : s.landingLocal ? `${assetBase}${s.landing}` : href(s.landing);
    const indexSrc = `${prefix}search-index.js`;
    return { locale, nav, label, href, secTitle, secLanding, localePages, availability, assetBase, indexSrc };
}

/* ── shared chrome ───────────────────────────────────────── */

function buildLocaleMenu(ctx, page) {
    const { locale, availability } = ctx;
    const pageFile = page === 'Home' ? 'index.html' : `${page}.html`;
    const items = LOCALES.map(loc => {
        if (loc.code === locale.code) return `<span class="on">${loc.label} <small>${esc(loc.name)}</small></span>`;
        // Not translated yet: show the code, unlinked, rather than a link into a 404.
        if (!availability.get(loc.code)?.has(page)) return `<span class="missing">${loc.label} <small>${esc(loc.name)}</small></span>`;
        let href;
        if (locale.code === 'en')   href = `${loc.code}/${pageFile}`;
        else if (loc.code === 'en') href = `../${pageFile}`;
        else                        href = `../${loc.code}/${pageFile}`;
        return `<a href="${href}" hreflang="${loc.hreflang}" lang="${loc.hreflang}">${loc.label} <small>${esc(loc.name)}</small></a>`;
    }).join('');
    return `<details class="lang-menu"><summary aria-label="${esc(ctx.nav.language)}">${locale.label}</summary><div class="lang-list">${items}</div></details>`;
}

function buildHreflangTags(page, availability) {
    const pageFile = page === 'Home' ? 'index.html' : `${page}.html`;
    const tags = LOCALES.filter(loc => availability.get(loc.code)?.has(page)).map(loc => {
        const url = loc.code === 'en'
            ? (page === 'Home' ? `${DOMAIN}/` : `${DOMAIN}/${pageFile}`)
            : (page === 'Home' ? `${loc.urlBase}` : `${loc.urlBase}${pageFile}`);
        return `<link rel="alternate" hreflang="${loc.hreflang}" href="${url}">`;
    });
    const en = page === 'Home' ? `${DOMAIN}/` : `${DOMAIN}/${pageFile}`;
    tags.push(`<link rel="alternate" hreflang="x-default" href="${en}">`);
    return tags.join('\n');
}

function head(ctx, { title, description, canonical, page, robots, extraHead, image = OG_IMAGE }) {
    const a = ctx.assetBase;
    const linkTags = canonical ? `<link rel="canonical" href="${canonical}">\n${page ? buildHreflangTags(page, ctx.availability) : ''}` : '';
    return `<!DOCTYPE html>
<html lang="${ctx.locale.hreflang}">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>${esc(title)}</title>
<meta name="description" content="${esc(description)}">
<meta name="theme-color" content="#020509">${robots ? `\n<meta name="robots" content="${esc(robots)}">` : ''}
${linkTags}
<meta property="og:title" content="${esc(title)}">
<meta property="og:description" content="${esc(description)}">${canonical ? `\n<meta property="og:url" content="${canonical}">` : ''}
<meta property="og:type" content="website">
<meta property="og:image" content="${esc(image)}">
<meta property="og:image:type" content="image/jpeg">
<meta property="og:image:width" content="1200">
<meta property="og:image:height" content="630">
<meta name="twitter:card" content="summary_large_image">
<meta name="twitter:image" content="${esc(image)}">
<link rel="icon" href="${a}favicon.ico" sizes="any">
<link rel="icon" type="image/png" sizes="192x192" href="${a}images/v2/icon-192.png">
<link rel="apple-touch-icon" href="${a}apple-touch-icon.png">
<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Exo+2:ital,wght@0,400;0,500;0,600;0,700;0,800;0,900;1,600&family=JetBrains+Mono:wght@400;600&family=Orbitron:wght@900&display=swap">
<link rel="stylesheet" href="${a}css/site.css">
<script src="${a}js/site.js" defer></script>${extraHead ? '\n' + extraHead : ''}
</head>`;
}

const ICON = {
    search:   '<svg width="15" height="15" viewBox="0 0 16 16" fill="none" stroke="currentColor" stroke-width="2"><circle cx="7" cy="7" r="5"/><path d="m11 11 4 4"/></svg>',
    download: '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><path d="M12 3v12m0 0-5-5m5 5 5-5M4 19h16"/></svg>',
    play:     '<svg viewBox="0 0 24 24" fill="currentColor"><path d="M8 5v14l11-7z"/></svg>',
};

function header(ctx, { page, section, solid, menuTarget }) {
    const { nav, href } = ctx;
    const home = href('Home');
    const items = SECTIONS.map(s => {
        const text = s.short ? s.short(nav) : ctx.secTitle(s);
        const cls = [['fs', 'sv'].includes(s.key) ? s.key : '', s.key === section ? 'active' : ''].filter(Boolean).join(' ');
        return `<a href="${ctx.secLanding(s)}"${cls ? ` class="${cls}"` : ''}>${esc(text)}</a>`;
    }).join('\n      ');
    return `<header class="site-header${solid ? ' solid' : ''}">
  <div class="wrap">
    <button class="menu-btn" type="button" data-target="${menuTarget}" aria-label="${esc(nav.menu)}">☰</button>
    <a class="wordmark" href="${home}"><span class="ring">Ei</span><span class="txt">ELITE <b>INTEL</b></span></a>
    <nav class="main-nav" aria-label="Main">
      ${items}
    </nav>
    <div class="header-tools">
      <button class="search-btn" type="button" data-palette>${ICON.search}<span class="lbl">${esc(nav.search_button)}</span><kbd>Ctrl K</kbd></button>
      ${page ? buildLocaleMenu(ctx, page) : ''}
      <a class="btn small" href="${section === 'sv' ? LINKS.sv_download : LINKS.download}">${esc(nav.download)}</a>
    </div>
  </div>${solid ? '\n  <div class="progress"></div>' : ''}
</header>`;
}

function footer(ctx) {
    const { nav, href, label } = ctx;
    const li = (to, text) => `<li><a href="${to}">${esc(text)}</a></li>`;
    const col = (title, rows) => `<div><h4>${esc(title)}</h4><ul>${rows.join('')}</ul></div>`;
    return `<footer class="site-footer">
  <div class="wrap">
    <div class="foot-grid">
      <div>
        <a class="wordmark" href="${href('Home')}"><span class="ring">Ei</span><span class="txt">ELITE <b>INTEL</b></span></a>
        <p class="foot-tag">${esc(nav.footer_tagline)}</p>
      </div>
      ${col('Elite Intel', ['Installation', 'UI', 'AllCommands', 'Mobile-HUD'].filter(HAS_PAGE).map(p => li(href(p), label(p))))}
      ${col(nav.section_lab, ['installing-local-llms', 'Install-LM-Studio-Linux', 'Install-LM-Studio-Windows', 'AMD-RX-7800XT-LLM-Setup'].map(p => li(href(p), label(p))))}
      ${col(nav.section_community, [
          li(LINKS.matrix, stripEmoji(nav.link_matrix)), li(href('Matrix-How-To'), label('Matrix-How-To')),
          li(LINKS.youtube, stripEmoji(nav.link_youtube)), li(LINKS.github, stripEmoji(nav.link_github)),
          li(LINKS.patreon, nav.link_patreon), li(LINKS.donate, nav.link_donate)])}
      ${col(nav.footer_legal, ['Privacy', 'Mobile-HUD-Privacy', 'Contact'].filter(HAS_PAGE).map(p => li(href(p), label(p))))}
    </div>
    <div class="foot-base">
      <span>${esc(nav.footer_note)}</span>
      <span>${LOCALES.map(l => l.label).join(' · ')}</span>
    </div>
  </div>
</footer>`;
}

// The Ctrl+K search box. Its index (search-index.js) loads on first open.
function palette(ctx) {
    const { nav } = ctx;
    // Every language's index sits next to its pages.
    return `<div class="palette-scrim" role="dialog" aria-label="${esc(nav.search_button)}" data-index="${ctx.indexSrc}" data-empty="${esc(nav.search_empty)}">
  <div class="panel palette"><div class="panel-in">
    <input type="search" placeholder="${esc(nav.search_placeholder)}" aria-label="${esc(nav.search_button)}">
    <ul></ul>
    <div class="hint">${esc(nav.search_keys)}</div>
  </div></div>
</div>`;
}

function bodyAttrs(ctx) {
    const { nav } = ctx;
    return `data-copy="${esc(nav.copy)}" data-copied="${esc(nav.copied)}" data-download-for="${esc(nav.download_for)}"`;
}

/* ── docs pages ──────────────────────────────────────────── */

function buildSidebar(ctx, activePage) {
    const { nav, label, href } = ctx;
    // A hand-written landing page (landingLocal) is named by its path, not by a page slug.
    const activeSec = SECTION_OF.get(activePage) || SECTIONS.find(s => s.landing === activePage)?.key;
    return SECTIONS.map(s => {
        const links = s.pages.map(p => {
            if (!Array.isArray(p)) {
                const to = p.local ? `${ctx.assetBase}${p.ext}` : p.ext;
                const ext = p.local ? '' : ' target="_blank" rel="noopener"';
                const on = p.ext === activePage ? ' class="active" aria-current="page"' : '';
                return `<a href="${to}"${ext}${on}>${esc(stripEmoji(nav[p.label]))}</a>`;
            }
            const [page, sub] = p;
            const cls = [sub ? 'sub' : '', page === activePage ? 'active' : ''].filter(Boolean).join(' ');
            const cur = page === activePage ? ' aria-current="page"' : '';
            return `<a href="${href(page)}"${cls ? ` class="${cls}"` : ''}${cur}>${esc(label(page))}</a>`;
        }).join('');
        return `<details class="sec-${s.key}"${s.key === activeSec ? ' open' : ''}><summary>${esc(ctx.secTitle(s))}</summary><div class="grp">${links}</div></details>`;
    }).join('\n    ');
}

function buildToc(toc, nav) {
    if (toc.length < 2) return '';
    const items = toc.map(h => `<li><a href="#${h.id}" class="h${h.level}">${esc(h.text)}</a></li>`).join('');
    return `<aside class="docs-toc" aria-label="${esc(nav.on_this_page)}">
    <h4>${esc(nav.on_this_page)}</h4>
    <ol>${items}</ol>
  </aside>`;
}

function buildPager(ctx, page) {
    const i = ORDER.indexOf(page);
    if (i < 0) return '';
    const { nav, href, label } = ctx;
    const prev = ORDER[i - 1], next = ORDER[i + 1];
    const card = (p, cls, small) => p
        ? `<a class="panel ${cls}" href="${href(p)}"><div class="panel-in"><small>${small}</small><b>${esc(label(p))}</b></div></a>`
        : '<span></span>';
    return `<nav class="pager" aria-label="${esc(nav.previous)} / ${esc(nav.next)}">
      ${card(prev, 'prev', `← ${esc(nav.previous)}`)}
      ${card(next, 'next', `${esc(nav.next)} →`)}
    </nav>`;
}

function docsNav(ctx, activePage) {
    const { nav } = ctx;
    return `<aside class="docs-nav" aria-label="${esc(nav.menu)}">
    <input class="nav-filter" type="search" placeholder="${esc(nav.nav_filter)}" aria-label="${esc(nav.nav_filter)}">
    ${buildSidebar(ctx, activePage)}
  </aside>`;
}

function renderDocPage(ctx, { page, title, h1, description, canonical, body, toc }) {
    const { nav, label, href, secLanding } = ctx;
    const secKey = SECTION_OF.get(page) || 'ei';
    const sec = SECTIONS.find(s => s.key === secKey);
    const heroClass = secKey === 'lab' ? ' lab-art' : '';
    const isSv = secKey === 'sv';
    return `${head(ctx, {
        title: isSv ? title : `${title} · Elite Intel`, description, canonical, page,
        image: isSv ? SV_OG_IMAGE : OG_IMAGE,
    })}
<body class="docs-page sec-${secKey}" ${bodyAttrs(ctx)}>
${header(ctx, { page, section: secKey, solid: true, menuTarget: '.docs-nav' })}

<div class="docs">
  ${docsNav(ctx, page)}

  <main class="docs-main" id="content">
    <nav class="crumbs" aria-label="Breadcrumb"><a href="${href('Home')}">${esc(label('Home'))}</a><span>/</span><a href="${secLanding(sec)}">${esc(ctx.secTitle(sec))}</a><span>/</span><span class="here">${esc(label(page))}</span></nav>
    <header class="page-hero${heroClass}">
      <span class="eyebrow">${esc(ctx.secTitle(sec))}</span>
      <h1>${h1 || esc(title)}</h1>
    </header>
    <article class="md">
${body}
    </article>
    ${buildPager(ctx, page)}
  </main>

  ${buildToc(toc, nav)}
</div>

${footer(ctx)}

${palette(ctx)}
</body>
</html>
`;
}

/* ── home page ───────────────────────────────────────────── */

// The home page is a template; its words come from _Home.md (English for any key a language lacks).
function loadHome(locale) {
    const en = loadKeyValues(path.join(WIKI_DIR, '_Home.md'));
    const own = locale.code === 'en' ? {} : loadKeyValues(path.join(locale.wikiDir, '_Home.md'));
    const t = { ...en, ...own };
    return new Proxy(t, { get: (o, k) => (k in o ? o[k] : `[${String(k)}]`) });
}

function renderHome(ctx) {
    const { nav, href, assetBase, locale } = ctx;
    const h = loadHome(locale);
    const img = p => `${assetBase}images/${p}`;
    const page = 'Home';
    const canonical = locale.urlBase;
    // The phone HUD and FrameShift Command cards link to their pages. On a branch without those
    // pages (production before 2.0) they still show, unlinked, with a "coming soon" tag.
    const hasHud = HAS_PAGE('Mobile-HUD');
    const hasFs  = HAS_PAGE('FrameShift-Command');
    const partnerCard = (to, colour, inner) => HAS_PAGE(to)
        ? `<a class="panel${colour ? ' ' + colour : ''} app-card${colour ? ' ' + colour : ''} reveal" href="${href(to)}"><div class="panel-in">${inner}
      </div></a>`
        : `<div class="panel${colour ? ' ' + colour : ''} app-card${colour ? ' ' + colour : ''} soon reveal"><div class="panel-in">${inner}
      </div></div>`;
    const soonTag = to => HAS_PAGE(to) ? '' : `<span class="soon-tag">${esc(h.soon_badge)}</span>`;
    const more = (to, text) => HAS_PAGE(to)
        ? `<span class="more">${esc(text)}</span>`
        : `<span class="more soon">${esc(h.soon_more)}</span>`;

    const chips = list => list.map(([c, k]) => `<span class="chip${c ? ' ' + c : ''}">${esc(h[k])}</span>`).join('');
    const comms = [1, 2, 3, 4, 5, 6].map(n => {
        const who = n % 2 ? 'cmdr' : 'vega';
        return `<p class="comms-line ${who}"><span class="who">${who === 'cmdr' ? esc(h.comms_cmdr) : 'VEGA'}</span><span class="say">${esc(h['comms_' + n])}</span></p>`;
    }).join('\n          ');

    const cap = (n, icon) => `<div class="cap">
        <div class="ico">${icon}</div>
        <h3>${esc(h[`cap${n}_title`])}</h3>
        <p>${esc(h[`cap${n}_text`])}</p>
        <span class="stat">${esc(h[`cap${n}_stat`])}</span>
      </div>`;
    const CAP_ICONS = [
        '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><rect x="9" y="3" width="6" height="11" rx="3"/><path d="M5 11a7 7 0 0 0 14 0M12 18v3"/></svg>',
        '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M4 10v4M8 7v10M12 4v16M16 8v8M20 11v2"/></svg>',
        '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><rect x="2" y="6" width="20" height="12" rx="2"/><path d="M6 10h.01M10 10h.01M14 10h.01M18 10h.01M7 14h10"/></svg>',
        '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><circle cx="12" cy="12" r="9"/><circle cx="12" cy="12" r="3"/><path d="M12 3v3M12 18v3M3 12h3M18 12h3"/></svg>',
        '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M3 5h18v11H3zM8 20h8M12 16v4"/><path d="M7 9h6M7 12h4"/></svg>',
        '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M12 3 4 6v6c0 5 3.5 8 8 9 4.5-1 8-4 8-9V6z"/><path d="m9 12 2 2 4-4"/></svg>',
    ];

    const labCard = (n, page, bars) => `<a class="panel violet reveal" href="${href(page)}"><div class="panel-in">
        <span class="chip violet">${esc(h[`lab${n}_chip`])}</span>
        <h3>${esc(h[`lab${n}_title`])}</h3>
        <p>${esc(h[`lab${n}_text`])}</p>
        <div class="lab-meter">${[1, 2, 3, 4].map(i => `<i${i <= bars ? ' class="on"' : ''}></i>`).join('')}</div>
        <span class="go">${esc(h.lab_open)}</span>
      </div></a>`;

    const COMM_ICONS = {
        matrix:  '<svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M4 4h16v12H8l-4 4z"/></svg>',
        youtube: '<svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><rect x="2" y="5" width="20" height="14" rx="3"/><path d="m10 9 5 3-5 3z" fill="currentColor"/></svg>',
        github:  '<svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M9 19c-4 1.5-4-2-6-2.5m12 5v-3.5c0-1 .1-1.4-.5-2 2.8-.3 5.5-1.4 5.5-6a4.6 4.6 0 0 0-1.3-3.2 4.2 4.2 0 0 0-.1-3.2s-1-.3-3.4 1.3a11.6 11.6 0 0 0-6 0C6.8 2.3 5.8 2.6 5.8 2.6a4.2 4.2 0 0 0-.1 3.2A4.6 4.6 0 0 0 4.4 9c0 4.6 2.7 5.7 5.5 6-.6.6-.6 1.2-.5 2V21"/></svg>',
        support: '<svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><path d="M12 21s-8-5-8-11a4.5 4.5 0 0 1 8-3 4.5 4.5 0 0 1 8 3c0 6-8 11-8 11z"/></svg>',
    };
    const commCard = (key, to, extra = '') => `<a class="panel reveal" href="${to}"><div class="panel-in">
        ${COMM_ICONS[key]}
        <h3>${esc(h[`comm_${key}_title`])}</h3><p>${esc(h[`comm_${key}_text`])}${extra}</p>
      </div></a>`;

    const html = `${head(ctx, { title: h.meta_title, description: h.meta_description, canonical, page })}
<body class="home" ${bodyAttrs(ctx)}>
${header(ctx, { page, section: null, solid: false, menuTarget: '.main-nav' })}

<main id="content">
<section class="hero">
  <canvas id="backdrop" aria-hidden="true"></canvas>
  <div class="wrap hero-grid">
    <div>
      <span class="eyebrow">${esc(h.hero_eyebrow)}</span>
      <h1>${inline(h.hero_title)}</h1>
      <p class="lede">${inline(h.hero_lede)}</p>
      <div class="cta-row">
        <a class="btn" href="${LINKS.download}">${ICON.download}<span data-os-label>${esc(h.hero_download)}</span></a>
        <a class="btn ghost" href="#see-it">${ICON.play} ${esc(h.hero_watch)}</a>
      </div>
      <p class="cta-note">${esc(h.hero_note)} · <a href="${href('Installation')}">${esc(h.hero_install_link)}</a></p>
      <div class="platforms">
        <span class="chip green"><span class="dot"></span>${esc(h.chip_linux)}</span>
        <span class="chip"><span class="dot"></span>${esc(h.chip_windows)}</span>
        ${hasHud ? `<span class="chip"><span class="dot"></span>${esc(h.chip_android)}</span>` : ''}
        <span class="chip"><span class="dot"></span>${esc(h.chip_languages)}</span>
      </div>
    </div>
    <div class="comms-wrap">
      <img class="emblem" src="${img('v2/vega-emblem.webp')}" alt="" aria-hidden="true">
      <div class="panel comms"><div class="panel-in">
        <div class="comms-head"><span class="wave"><i></i><i></i><i></i><i></i><i></i></span> COMMS · VEGA <span class="live"><span class="dot pulse"></span>LIVE</span></div>
        <div class="comms-body" aria-label="${esc(h.comms_label)}">
          ${comms}
        </div>
        <div class="comms-foot">
          <div>${esc(h.comms_speech)}<b>${esc(h.comms_local)}</b></div>
          <div>${esc(h.comms_brain)}<b>${esc(h.comms_local)}</b></div>
          <div>${esc(h.comms_voice)}<b>${esc(h.comms_local)}</b></div>
        </div>
      </div></div>
    </div>
  </div>
</section>

<section id="fleet">
  <div class="wrap">
    <div class="head-split">
      <div class="section-head reveal">
        <span class="eyebrow">${esc(h.fleet_eyebrow)}</span>
        <h2>${inline(h.fleet_title)}</h2>
        <p>${esc(h.fleet_lede)}</p>
      </div>
      <img class="art reveal" src="${img('v2/fleet-desk.webp')}" alt="" aria-hidden="true" loading="lazy">
    </div>
    <div class="fleet">
      <a class="panel app-card reveal" href="${href('Installation')}"><div class="panel-in">
        <div class="shot"><img src="${img('app_ei_shot' in h ? h.app_ei_shot : 'V2.0.png')}" alt="${esc(h.app_ei_alt)}" loading="lazy"></div>
        <div class="body">
          <span class="ver">${esc(h.app_ei_ver)}</span>
          <h3>Elite <em>Intel</em></h3>
          <p>${esc(h.app_ei_text)}</p>
          <div class="chips">${chips([['green', 'chip_linux_short'], ['', 'chip_windows'], ['', 'chip_open_source']])}</div>
          <span class="more">${esc(h.app_ei_more)}</span>
        </div>
      </div></a>
      ${partnerCard('Mobile-HUD', '', `
        <div class="shot phone"><img src="${img('mobile-hud-landscape.png')}" alt="${esc(h.app_hud_alt)}" loading="lazy">${soonTag('Mobile-HUD')}</div>
        <div class="body">
          <span class="ver">${esc(h.app_hud_ver)}</span>
          <h3>Elite Intel <em>HUD</em></h3>
          <p>${esc(h.app_hud_text)}</p>
          <div class="chips">${chips([['green', 'chip_android_version'], ['', 'chip_display_only']])}</div>
          ${more('Mobile-HUD', h.app_hud_more)}
        </div>`)}
      ${partnerCard('FrameShift-Command', 'orange', `
        <div class="shot"><img src="${img('fsc-dashboard.png')}" alt="${esc(h.app_fs_alt)}" loading="lazy">${soonTag('FrameShift-Command')}</div>
        <div class="body">
          <span class="ver">${esc(h.app_fs_ver)}</span>
          <h3>FrameShift <em>Command</em></h3>
          <p>${esc(h.app_fs_text)}</p>
          <span class="by">${esc(h.app_fs_by)}</span>
          <div class="chips">${chips([['orange', 'chip_linux_short'], ['orange', 'chip_windows']])}</div>
          ${more('FrameShift-Command', h.app_fs_more)}
        </div>`)}
    </div>

    <div class="together reveal">
      <div class="together-text">
        <h3>${inline(h.together_title)}</h3>
        <p>${esc(h.together_lede)}</p>
        <ul class="ticks orange">
          <li>${inline(h.together_1)}</li>
          <li>${inline(h.together_2)}</li>
          <li>${inline(h.together_3)}</li>
          <li>${inline(h.together_4)}</li>
        </ul>
        <p class="together-note">${esc(h.together_note)} ${hasFs
            ? `<a href="${href('FrameShift-Command')}">${esc(h.together_link)}</a>`
            : `<span class="soon-note">${esc(h.soon_more)}</span>`}</p>
      </div>
      <div class="panel orange together-shot"><div class="panel-in"><img src="${img('fsc-and-ei-side-by-side.png')}" alt="${esc(h.together_alt)}" loading="lazy">${soonTag('FrameShift-Command')}</div></div>
    </div>
  </div>
</section>

<div class="rule"></div>

<section id="systems">
  <div class="wrap">
    <div class="section-head reveal">
      <span class="eyebrow">${esc(h.caps_eyebrow)}</span>
      <h2>${inline(h.caps_title)}</h2>
      <p>${esc(h.caps_lede)}</p>
    </div>
    <div class="caps reveal">
      ${CAP_ICONS.map((icon, i) => cap(i + 1, icon)).join('\n      ')}
    </div>
  </div>
</section>

<section class="linux-band" id="linux">
  <div class="wrap linux-grid single">
    <div class="reveal">
      <span class="eyebrow">${esc(h.linux_eyebrow)}</span>
      <div class="section-head">
        <h2>${inline(h.linux_title)}</h2>
        <p>${esc(h.linux_lede)}</p>
      </div>
      <ul class="ticks">
        <li>${esc(h.linux_1)}</li>
        <li>${esc(h.linux_2)}</li>
        <li>${esc(h.linux_3)}</li>
        <li>${esc(h.linux_4)}</li>
      </ul>
    </div>
  </div>
</section>

<section id="lab">
  <div class="wrap">
    <div class="head-split lab-head">
      <div class="section-head reveal">
        <span class="eyebrow">${esc(h.lab_eyebrow)}</span>
        <h2>${inline(h.lab_title)}</h2>
        <p>${esc(h.lab_lede)}</p>
      </div>
      <div class="panel violet term reveal"><div class="panel-in">
        <div class="term-bar"><i></i><i></i><i></i><span>cmdr@cockpit: ~</span></div>
<pre><span class="c"># ${esc(h.term_comment_brain)}</span>
<span class="p">$</span> lms daemon up
<span class="p">$</span> lms load google/gemma-4-e4b --context-length 8192 --gpu max
<span class="ok">✔</span> model loaded
<span class="p">$</span> lms server start --bind 0.0.0.0
<span class="ok">✔</span> listening on :1234

<span class="c"># ${esc(h.term_comment_cockpit)}</span>
<span class="ok">✔</span> ${esc(h.term_speech)}   <span class="ok">✔</span> ${esc(h.term_voice)}
<span class="ok">✔</span> ${esc(h.term_brain)}
VEGA: ${esc(h.term_vega)}<span class="caret"></span></pre>
      </div></div>
    </div>
    <div class="lab">
      ${labCard(1, 'Install-LM-Studio-Linux', 2)}
      ${labCard(2, 'Install-LM-Studio-Windows', 1)}
      ${labCard(3, 'AMD-RX-7800XT-LLM-Setup', 3)}
      ${labCard(4, 'LM-Studio-Ubuntu-Server', 4)}
    </div>
    <p class="lab-key">${esc(h.lab_key)} <a href="${href('cloud-llm-options')}">${esc(h.lab_cloud)}</a></p>
  </div>
</section>

<section id="see-it">
  <div class="wrap">
    <div class="section-head reveal">
      <span class="eyebrow">${esc(h.video_eyebrow)}</span>
      <h2>${inline(h.video_title)}</h2>
    </div>
    <div class="panel video-frame reveal"><div class="panel-in">
      <a class="yt" href="https://www.youtube.com/watch?v=fo9oIDTzJAs" data-id="fo9oIDTzJAs" aria-label="${esc(nav.video_play)}" style="background-image:url('https://i.ytimg.com/vi/fo9oIDTzJAs/maxresdefault.jpg')">
        <span class="play"><svg width="34" height="34" viewBox="0 0 24 24" fill="currentColor"><path d="M8 5v14l11-7z"/></svg></span>
      </a>
    </div></div>
  </div>
</section>

<section id="community" class="ships-band">
  <div class="wrap">
    <div class="section-head reveal">
      <span class="eyebrow">${esc(h.comm_eyebrow)}</span>
      <h2>${inline(h.comm_title)}</h2>
      <p>${esc(h.comm_lede)}</p>
    </div>
    <div class="comm">
      ${commCard('matrix', LINKS.matrix)}
      ${commCard('youtube', LINKS.youtube)}
      ${commCard('github', LINKS.github)}
      ${commCard('support', LINKS.patreon)}
    </div>
    <p class="comm-more"><a href="${href('Matrix-How-To')}">${esc(h.comm_matrix_howto)}</a> · <a href="${LINKS.donate}">${esc(nav.link_donate)}</a></p>
  </div>
</section>
</main>

${footer(ctx)}

${palette(ctx)}
</body>
</html>
`;
    fs.writeFileSync(path.join(locale.outDir, 'index.html'), html, 'utf8');
    console.log(`  [${locale.code}] index.html`);
    return { canonical, title: h.meta_title };
}

/* ── hand-written app pages ──────────────────────────────── */

const APP_PAGES = ['test', 'ops-aec9172a', 'starvizion'];

// _page.html: an optional leading <!-- key: value --> block (title, full_title, description, canonical,
// robots, section, image). full_title replaces "title · Elite Intel"; image is the link preview, 1200 x 630.
// A page with a canonical address and no robots line goes into the sitemap. Then come
// any <style> blocks (moved into <head>), then the page body, scripts included.
function renderAppPage(ctx, folder) {
    const srcFile = path.join(ROOT, folder, '_page.html');
    if (!fs.existsSync(srcFile)) { console.log(`  ${folder}/_page.html not found, skipping`); return; }
    let src = fs.readFileSync(srcFile, 'utf8');
    let meta = {};
    const m = src.match(/^\s*<!--([\s\S]*?)-->/);
    if (m) { meta = parseKeyValues(m[1]); src = src.slice(m[0].length); }
    const styles = [];
    src = src.replace(/<style>[\s\S]*?<\/style>\s*/g, st => { styles.push(st.trim()); return ''; });

    src = playClips(dropMissingFigures(src, folder));

    // A page that is the front page of a docs section gets that section's menu beside it.
    const landing = `${folder}/index.html`;
    const hasMenu = SECTIONS.some(s => s.landingLocal && s.landing === landing);
    const main = `<main class="${hasMenu ? 'docs-main' : 'app-main'}" id="content">
${src.trim()}
</main>`;

    const html = `${head(ctx, { title: meta.full_title || `${meta.title || folder} · Elite Intel`, description: meta.description || '',
        canonical: meta.canonical, page: null, robots: meta.robots, extraHead: styles.join('\n'), image: meta.image })}
<body class="app-page${meta.section ? ` sec-${meta.section}` : ''}" ${bodyAttrs(ctx)}>
${header(ctx, { page: null, section: meta.section || null, solid: true, menuTarget: hasMenu ? '.docs-nav' : '.main-nav' })}

${hasMenu ? `<div class="docs no-toc">\n  ${docsNav(ctx, landing)}\n\n  ${main}\n</div>` : main}

${footer(ctx)}

${palette(ctx)}
</body>
</html>
`;
    fs.writeFileSync(path.join(ROOT, folder, 'index.html'), html, 'utf8');
    console.log(`  ${folder}/index.html`);
    return meta.canonical && !meta.robots ? meta.canonical : null;
}

/* ── search index ────────────────────────────────────────── */

function writeSearchIndex(ctx, entries) {
    const sections = Object.fromEntries(SECTIONS.map(s => [s.key, ctx.secTitle(s)]));
    const data = { sections, pages: entries };
    fs.writeFileSync(path.join(ctx.locale.outDir, 'search-index.js'),
        `window.SEARCH_INDEX=${JSON.stringify(data)};\n`, 'utf8');
    console.log(`  [${ctx.locale.code}] search-index.js`);
}

/* ── sitemap ─────────────────────────────────────────────── */

function buildSitemap(allPages) {
    const entries = allPages.map(({ localeUrls }) => {
        const alts = localeUrls.map(({ hreflang, url }) =>
            `    <xhtml:link rel="alternate" hreflang="${hreflang}" href="${url}"/>`
        ).join('\n');
        // Primary URL is English; a page that exists only in some locales (mid-translation) uses
        // whichever locale does have it rather than failing the whole build.
        const primary = localeUrls.find(l => l.hreflang === 'en') || localeUrls[0];
        return `  <url>\n    <loc>${primary.url}</loc>\n${alts}\n  </url>`;
    }).join('\n');

    return `<?xml version="1.0" encoding="UTF-8"?>
<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9"
        xmlns:xhtml="http://www.w3.org/1999/xhtml">
${entries}
</urlset>
`;
}

/* ── clean old generated files ───────────────────────────── */

function cleanOutputs() {
    for (const f of fs.readdirSync(ROOT)) {
        if (f.endsWith('.html') || f === 'search-index.js') fs.unlinkSync(path.join(ROOT, f));
    }
    for (const loc of LOCALES) {
        if (loc.code === 'en') continue;
        if (fs.existsSync(loc.outDir)) fs.rmSync(loc.outDir, { recursive: true, force: true });
        fs.mkdirSync(loc.outDir, { recursive: true });
    }
}

/* ── build one locale ────────────────────────────────────── */

async function buildLocale(locale, marked, sitemapIndex, availability) {
    const { code, wikiDir, outDir, urlBase, assetBase } = locale;

    if (!fs.existsSync(wikiDir)) {
        console.log(`  [${code}] wiki dir not found, skipping`);
        return;
    }

    const ctx = makeContext(locale, availability);
    const track = (page, url) => {
        if (!sitemapIndex.has(page)) sitemapIndex.set(page, []);
        sitemapIndex.get(page).push({ hreflang: locale.hreflang, url });
    };
    const search = [];

    const home = renderHome(ctx);
    track('Home', home.canonical);
    search.push({ t: ctx.label('Home'), u: ctx.href('Home'), s: 'ei', h: [] });

    const mdFiles = fs.readdirSync(wikiDir)
        .filter(f => f.endsWith('.md') && !SKIP.has(path.basename(f, '.md')));

    for (const file of mdFiles) {
        const page = path.basename(file, '.md');

        let md = fs.readFileSync(path.join(wikiDir, file), 'utf8');
        md = preprocessMd(md, ctx.nav);

        const title       = extractTitle(md) || page.replace(/-/g, ' ');
        const description = extractDescription(md);
        const canonical   = `${urlBase}${page}.html`;

        let body = postprocessHtml(playClips(dropMissingImages(marked.parse(md), page)), assetBase);
        const taken = takeH1(body);
        const anchored = anchorHeadings(taken.html);
        const pageTitle = taken.h1 ? stripTags(taken.h1) || title : title;

        const html = renderDocPage(ctx, { page, title: pageTitle, h1: taken.h1, description, canonical, body: anchored.html, toc: anchored.toc });
        fs.writeFileSync(path.join(outDir, `${page}.html`), html, 'utf8');
        track(page, canonical);
        search.push({ t: ctx.label(page), u: `${page}.html`, s: SECTION_OF.get(page) || 'ei', h: anchored.toc.map(x => [x.text, x.id]) });

        console.log(`  [${code}] ${page}.html`);
    }

    // Pages this locale has not translated: search them in English rather than not at all.
    const have = new Set(search.map(e => e.u));
    for (const page of ORDER) {
        if (!have.has(`${page}.html`) && !ctx.localePages.has(page)) {
            search.push({ t: ctx.label(page), u: ctx.href(page), s: SECTION_OF.get(page), h: [] });
        }
    }
    writeSearchIndex(ctx, search);
}

/* ── main ────────────────────────────────────────────────── */

async function main() {
    const marked = await loadMarked();
    marked.use({ gfm: true, breaks: false });

    console.log('Cleaning old output…');
    cleanOutputs();

    const sitemapIndex = new Map();

    // What each locale has, computed before any page is rendered: the locale switcher on page X
    // needs to know about every other locale's copy of X.
    const availability = new Map(LOCALES.map(loc => [loc.code, pageSetFor(loc.wikiDir)]));

    for (const locale of LOCALES) {
        await buildLocale(locale, marked, sitemapIndex, availability);
    }

    const en = LOCALES.find(l => l.code === 'en');
    for (const folder of APP_PAGES) {
        const url = renderAppPage(makeContext(en, availability, '../'), folder);
        if (url) sitemapIndex.set(folder, [{ hreflang: en.hreflang, url }]);
    }

    const allPages = Array.from(sitemapIndex.entries()).map(([page, localeUrls]) => ({ page, localeUrls }));
    fs.writeFileSync(path.join(ROOT, 'sitemap.xml'), buildSitemap(allPages), 'utf8');
    console.log('  sitemap.xml');

    fs.writeFileSync(
        path.join(ROOT, 'robots.txt'),
        `User-agent: *\nAllow: /\nSitemap: ${DOMAIN}/sitemap.xml\n`,
        'utf8'
    );
    console.log('  robots.txt');

    const totalPages = Array.from(sitemapIndex.values()).reduce((n, arr) => n + arr.length, 0);
    if (missingImages.size) {
        console.log('\nPictures not in images/ yet, left out of the pages:');
        for (const [src, pages] of [...missingImages].sort()) console.log(`  ${src}  (${[...pages].join(', ')})`);
    }
    console.log(`\nDone  ${totalPages} pages across ${LOCALES.length} locales`);
}

main().catch(err => { console.error(err); process.exit(1); });
