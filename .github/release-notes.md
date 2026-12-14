### New
- Rules update once a day in the background, without opening the app
- Ads are hidden before the page is drawn, on WebViews that support it
- Your own CSS rules, added from the app
- Highlight mode: outlines what would be hidden, with a counter that lists the matching rules
- Amazon links you share or copy lose their tracking
- Spanish translation
- The message shown when Amazon opens can be turned off

### Changes
- Rules now update from this repository's list instead of the AmznKiller one
- The home and About screens show important notes and the improvements over AmznKiller

### Bug Fixes
- The rule list build stops if a source fails to download, instead of publishing fewer rules
- A rule with an unclosed bracket or quote is skipped instead of breaking the rules after it
