# TYPE-MOON：無限命運 — Android Prototype 0.1

這是一個 Android Studio / Kotlin / Jetpack Compose 原型專案。此版本提供五個主要分頁與互動小說介面骨架，尚未完成 GPT API、資料庫持久化、立繪資產與匯出實作。

## 開啟方式
1. 安裝 Android Studio（建議使用支援 AGP 8.7.3 的版本）。
2. 解壓縮專案。
3. Android Studio 選擇 Open，開啟本資料夾。
4. 等待 Gradle Sync，使用 Android Emulator 或 Android 裝置執行 `app`。

## 已包含
- 首頁、故事閱讀、女性角色圖鑑、世界資料庫、存檔／小說導出規劃。
- 深色魔術風格 UI。
- 自訂行動輸入原型。
- Ultimate 2.0 互動小說優先規則的介面說明。
- 女性角色圖鑑的相遇解鎖規則（原型中角色皆顯示鎖定，不會假裝已相遇）。

## 尚未完成
- GPT 即時生成：需要安全的後端服務與有效 API 金鑰。
- 本機 Room 資料庫與完整存檔匯入／匯出。
- 每位女角的原著風格立繪資產與圖鑑卡片。
- 故事結局後多輪小說整理及 TXT／Markdown 檔案生成。
- APK 簽署與發佈。

## GPT 串接安全設計
不要把 OpenAI API Key 寫入 Android App、BuildConfig、資源檔或 Git。正式版應由 App 呼叫你自己的 HTTPS 後端，再由後端呼叫模型 API。後端負責保存 API Key、管理對話上下文、存檔摘要與輸出整理流程。

## 建議後端 API 合約
`POST /v1/story/continue`
```json
{
  "save_state": "完整存檔 JSON 或摘要",
  "player_action": "玩家行動",
  "system_rules": "Ultimate 2.0",
  "response_format": "novel_with_choices"
}
```
回傳：
```json
{
  "story_text": "小說正文",
  "choices": ["選項 A", "選項 B", "選項 C"],
  "state_patch": {},
  "save_summary": "本回合摘要"
}
```

## 結局後整理流程
1. continuity_review：檢查時間、地點、人物知識、關係、能力、因果與伏筆。
2. novel_structure：把互動回合整理成章節、場景與自然轉場。
3. prose_edit：改寫為連貫的網路小說敘事，保留玩家決策與原意。
4. final_proof：再次核對設定與文字，輸出 Markdown／TXT。
