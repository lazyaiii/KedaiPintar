# KedaiPintar - AI business partner for small sellers
WIX1002 FOP Hackathon · The Javateers · Track 5: Business & Productivity · SDG 8 + SDG 12

Every morning KedaiPintar tells a small shop owner what to restock, what to put on promo before it
expires, and whether the week made money - and writes the WhatsApp promo post in BM and English.

**Backend:** Java (all logic, data, files, exceptions) · **Frontend:** Java Swing window (top-tab layout, hand-drawn 7-day sales chart) **and** a text menu that reads input with `Scanner` (`TextMenu.java`) · **No external libraries.**

## How to run (VS Code)
1. Install **JDK 17 or newer** and the VS Code extension **"Extension Pack for Java"**.
2. In VS Code: **File > Open Folder** and choose this `KedaiPintar` folder (the one with `src` and `data`).
3. (Optional, for the AI) copy `config.example.txt` to a new file `config.txt` and fill in the API URL, key and model.
   Without it the app still runs - the AI screen shows offline tips instead.
4. Open `src/kedaipintar/Main.java` and click **Run** (or press F5 and pick "Run KedaiPintar").
   The terminal asks **1** (open the window) or **2** (text menu with Scanner). Both use the same data, rules and AI.
5. Log in:  **owner / owner123** (Owner - every screen)  or  **ali / ali123** (Cashier - Sell + Inventory only).

IntelliJ / NetBeans: open the folder, mark `src` as the source root, set the working directory to this folder, run `kedaipintar.Main`.

Command line:
```
javac -d bin $(find src -name "*.java")
java -cp bin kedaipintar.Main
```
Always run from this folder so the program finds `data/` and `config.txt`.

## Users and what they can do
| Role | Window screens | Text menu |
|---|---|---|
| Owner | Dashboard, Sell, Inventory (add/edit/delete), Expenses, AI Advisor, Reports | 1-9: list, search, sell, attention, add expense, daily/weekly report, AI briefing, AI promo |
| Cashier | Sell, Inventory (view and search only) | 1-4: list, search, sell, attention |

## Business rules
1. Cannot sell more than the stock -> `InsufficientStockException`
2. Expired perishables cannot be sold -> `ExpiredProductException`
3. Empty fields, letters in number boxes, negative numbers, commas in names, sell price below cost, bad dates -> `InvalidInputException`
4. Unknown product ID / search with no result -> `ProductNotFoundException`
5. 3 wrong logins in a row lock the login until restart -> `LoginFailedException`
6. Stock at or below a product's alert level shows on the Dashboard (Restock soon)
7. Perishables expiring within 2 days get a promo suggestion (today 50%, 1 day 30%, 2 days 20%)
8. Cashiers cannot open Owner screens; only the Owner can add, edit or delete products
9. Every sale, product change and expense is saved to its .txt file immediately
10. AI unavailable (no key / no internet / server error) -> `AIServiceException` -> offline tips, app keeps working

## Classes (39)
| Package | Classes |
|---|---|
| `model` | **User** (abstract) -> Owner, Cashier · **Product** (abstract) -> PerishableProduct, PackagedProduct · Sale · Expense · Screens |
| `data` | Shop (the backend the GUI calls) · Inventory · SalesBook · ExpenseBook · UserManager · FileManager · ReportGenerator · InputValidator |
| `ai` | AIHelper (`String ask(String prompt)`) · AdvisorService · RuleAdvisor |
| `exceptions` | AIServiceException · InsufficientStockException · ExpiredProductException · InvalidInputException · ProductNotFoundException · LoginFailedException |
| `gui` | **BasePanel** (abstract) -> DashboardPanel, PosPanel, InventoryPanel, ExpensePanel, AdvisorPanel, ReportPanel · MainFrame · LoginFrame · SalesChart · Theme · ArrayTableModel |
| `kedaipintar` | Main |

All objects are stored in plain arrays with an int counter (e.g. `Product[] products` + `int productCount`).
No ArrayList / HashMap / LinkedList or other collections are used to store objects.

## Data files (in `data/`)
| File | Line format | Example |
|---|---|---|
| users.txt | ROLE,username,password,name | `OWNER,owner,owner123,Kak Ani` |
| products.txt (perishable) | PER,id,name,category,cost,price,qty,alertLevel,expiryDate | `PER,P002,Kuih Lapis,Food,0.80,1.50,26,10,2026-12-04` |
| products.txt (packaged) | PKG,id,name,category,cost,price,qty,alertLevel | `PKG,P008,Teh Tarik 3-in-1 Pack,Drinks,8.00,12.90,4,6` |
| sales.txt | saleId,dateTime,productId,productName,qty,total,profit,cashier | `S0001,2026-11-20 07:14,P002,Kuih Lapis,2,3.00,1.40,ali` |
| expenses.txt | id,date,category,description,amount | `E001,2026-11-20,Rent,Stall rent,300.00` |
| reports/daily_DATE.txt, weekly_DATE.txt | plain-text reports saved from the Reports screen | |
| ai_log.txt (project folder) | `[yyyy-MM-dd HH:mm:ss] AI reply` (new lines shown as " \| ") | every AI answer shown to a user |
| config.txt (project folder) | KEY=value | API_URL, API_KEY, MODEL - not in GitHub |

## AI feature
All AI requests go through `AIHelper.ask(String prompt)`: it reads `config.txt`, builds the JSON request with
String methods, sends it with `java.net.HttpURLConnection`, cuts the answer out of the JSON with `indexOf` /
`substring`, and appends it to `ai_log.txt`. Works with any OpenAI-style chat completions API.
- **Morning Briefing:** sends the last 7 days of sales per product, stock, expiry warnings and expenses
  (this week vs last week); the AI answers with one summary line + 3 actions for today.
- **Promo Post Writer:** a short WhatsApp/Instagram post in Bahasa Melayu and English for any product,
  including the suggested discount for items about to expire.
- **Fallback:** if `AIHelper` throws `AIServiceException`, `RuleAdvisor` gives rule-based tips from the same data.

## Setup for the evaluator
1. Copy `config.example.txt` to `config.txt` in this folder.
2. Fill in `API_URL` (the full chat completions URL), `API_KEY` and `MODEL`.
3. Run the app and open **AI Advisor**.
