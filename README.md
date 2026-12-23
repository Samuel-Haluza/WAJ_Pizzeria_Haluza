# Pizzeria Konštantína Filozofa v Nitre

Semestrálny projekt z predmetu **Webové aplikácie na platforme Java (KI/WAJ/22)**, UKF Nitra, 2026.

Webová aplikácia pizzerie: zákazník si objedná pizzu z ponuky, kuchár ju pripraví a kuriér doručí.
Aplikácia je monolit Spring Boot MVC + Thymeleaf nad databázou MySQL.

**Tím:** jednotlivec (variant A, 1-členný tím)

| Meno | Rola v tíme |
|---|---|
| Samuel Haluza | celý projekt |

---

## Použité technológie

- Java 21, Spring Boot 4.2 (Spring MVC, Spring Data JPA / Hibernate, Spring Security, Bean Validation)
- Thymeleaf + Thymeleaf Layout Dialect + Thymeleaf Extras Spring Security, Bootstrap 5.3
- MySQL 8.4 (funguje aj MySQL 8+ alebo MariaDB 10.5+ v XAMPP)
- Maven (priložený Maven Wrapper `mvnw`)

## Štruktúra odovzdania

| Súbor / priečinok | Obsah |
|---|---|
| `database/create_script.sql` | vytvorenie celej databázy **bez** demo dát |
| `database/demo_data.sql` | vloženie demo dát do databázy vytvorenej `create_script.sql` |
| `database/db_full.sql` | vytvorenie celej databázy **vrátane** demo dát |
| `database/er_diagram.png` | E-R diagram exportovaný z MySQL Workbench |
| `docker-compose.yml` | voliteľne: MySQL + phpMyAdmin v Dockeri |
| `src/main/java/sk/ukf/pizzeria` | zdrojový kód (`config`, `controller`, `dto`, `entity`, `enums`, `exception`, `repository`, `service`) |
| `src/main/resources/templates` | Thymeleaf šablóny |

---

## Konfigurácia a spustenie

### 1. Databáza

Aplikácia sa pripája na `jdbc:mysql://localhost:3306/pizzeria` s používateľom **root** a heslom **root**.
Schému vytvárajú SQL skripty, Hibernate ju pri štarte iba overí (`ddl-auto=validate`), preto treba databázu
pripraviť **pred** spustením aplikácie. Stačí jedna z dvoch možností:

**Možnosť A – Docker (napr. Docker Desktop alebo Rancher Desktop)**

```bash
docker compose up -d
```

Pri prvom štarte sa automaticky spustí `create_script.sql` a `demo_data.sql`.
phpMyAdmin je na http://localhost:8081.
Návrat databázy do pôvodného stavu s demo dátami: `docker compose down -v` a znova `docker compose up -d`.

**Možnosť B – vlastný MySQL / MariaDB (napr. XAMPP)**

1. Spustite MySQL a v phpMyAdmin (karta *Import*) alebo v MySQL Workbench spustite `database/db_full.sql`.
   Skript databázu `pizzeria` vytvorí znova aj s demo dátami.
2. Ak má váš používateľ iné meno alebo heslo ako root / root, nastavte ho premennými prostredia
   `DB_USERNAME` a `DB_PASSWORD`. Napríklad XAMPP má predvolene root bez hesla:

   ```powershell
   $env:DB_PASSWORD = ""
   ```

### 2. Aplikácia

Treba mať nainštalovanú **Javu 21 alebo novšiu** (premenná `JAVA_HOME`). Maven netreba, stačí priložený wrapper:

```bash
# Windows
mvnw.cmd spring-boot:run
# Linux / macOS
./mvnw spring-boot:run
```

Prípadne projekt otvorte v IntelliJ IDEA a spustite triedu `sk.ukf.pizzeria.PizzeriaApplication`.

Aplikácia beží na **http://localhost:8080**.

Testy (potrebujú bežiacu databázu s demo dátami): `mvnw.cmd test`

---

## Demo používatelia

Všetci demo používatelia majú heslo **`heslo123`**.

| Email | Rola | Meno | Čo je pripravené v demo dátach |
|---|---|---|---|
| `zakaznik@pizzeria.sk` | Zákazník | Ján Novák | 2 položky v košíku, objednávky vo všetkých stavoch (#1, #3, #5, #7, #8) |
| `zakaznik2@pizzeria.sk` | Zákazník | Mária Kováčová | objednávky #2, #4, #6 |
| `kuchar@pizzeria.sk` | Kuchár (aj správca ponuky) | Peter Horváth | pripravuje objednávku #3 |
| `kuchar2@pizzeria.sk` | Kuchár (aj správca ponuky) | Lucia Balážová | pripravil objednávky #4 a #6 |
| `kurier@pizzeria.sk` | Kuriér | Tomáš Varga | vezie objednávku #5 |
| `kurier2@pizzeria.sk` | Kuriér | Martin Tóth | doručil objednávku #6 |

Nový účet z registrácie je vždy **zákazník**. Rolu si používateľ zvoliť nemôže.

Stavy objednávky: **Nová → V príprave → Pripravená → Na rozvoze → Doručená**, prípadne **Zrušená**
(zrušiť sa dá iba nová objednávka).

---

## Postup overenia hlavných funkcií

Odporúčame začať s čistou databázou (pozri *Konfigurácia a spustenie*).

### Neprihlásený návštevník

1. Otvorte http://localhost:8080. Zobrazí sa ponuka pízz (vyradená pizza Funghi v nej nie je).
2. Vyhľadajte napr. `di` a vyberte tag *Novinka* – zostanú pizze Di Mare a Di Parma.
3. Kliknite na pizzu – detail s ingredienciami, základom a cenami veľkostí.
4. Otvorte http://localhost:8080/customer/cart – presmeruje na prihlásenie.
5. Zaregistrujte sa (Registrovať sa). Skúste aj neplatné údaje, napr. zlý telefón alebo email `zakaznik@pizzeria.sk`
   (už existuje) – zobrazia sa slovenské chybové hlášky a vyplnené údaje zostanú.

### Zákazník (`zakaznik@pizzeria.sk`)

1. V detaile pizze vyberte veľkosť a počet a kliknite **Pridať do košíka**. V hlavičke sa zvýši počet v košíku.
   Počet nad 20 kusov jednej pizze server odmietne.
2. **Košík** – zmeňte počet alebo položku odstráňte.
3. **Pokračovať k objednávke** – adresa sa predvyplní z profilu. Vyskúšajte prázdnu ulicu alebo zlé PSČ (chyby),
   potom objednávku odošlite. Cena sa počíta na serveri z aktuálneho cenníka, košík sa vyprázdni.
4. **Moje objednávky** – zoznam a detail objednávky s priebehom stavov.
5. Novú objednávku zrušte tlačidlom **Zrušiť objednávku**. Objednávka #3 (v príprave) sa zrušiť nedá.
6. Bonus: v detaile objednávky #8 kliknite **Objednať znova** – Margherita sa pridá do košíka za aktuálnu cenu,
   vyradená Funghi sa preskočí.
7. Cudzia objednávka http://localhost:8080/customer/orders/2 vráti **403**, http://localhost:8080/cook/orders tiež **403**.
8. **Môj profil** a **Zmena hesla** v menu používateľa. Zmena profilu nemení údaje v starších objednávkach.

### Kuchár (`kuchar@pizzeria.sk`)

1. Po prihlásení sa otvorí **Kuchyňa** – nové objednávky (#1, #2) a objednávky, ktoré pripravuje (#3).
2. **Prevziať a začať pripravovať** pri objednávke #1, potom **Pripravená na rozvoz**.
3. AJAX: nechajte Kuchyňu otvorenú a v inom prehliadači (alebo okne inkognito) vytvorte objednávku ako zákazník.
   Do 15 sekúnd sa v Kuchyni bez obnovenia stránky zobrazí „Prišli nové objednávky“.
4. Objednávku, ktorú prevzal iný kuchár, nemožno prevziať ani označiť ako pripravenú (hláška alebo 403).
5. **Správa ponuky** – pridajte pizzu (aspoň jedna veľkosť; stredná nesmie byť lacnejšia ako malá), upravte ju,
   vyraďte ju z ponuky (zmizne zo stránky ponuky) a znova zaraďte.
6. **Ingrediencie** a **Tagy** – pridanie, úprava, vyradenie a obnovenie. Duplicitný názov sa odmietne,
   vegánska ingrediencia musí byť aj vegetariánska.

### Kuriér (`kurier@pizzeria.sk`)

1. Po prihlásení sa otvorí **Rozvoz** – pripravené objednávky s adresou, telefónom a sumou na zaplatenie.
2. **Prevziať a vyraziť** – objednávka prejde do stavu Na rozvoze.
3. **Doručená** – objednávka je doručená. Zákazník vidí v detaile celý priebeh stavov.
4. Objednávku iného kuriéra nemožno označiť ako doručenú (403). Stránka Kuchyňa vráti 403.

### Chybové stavy

- Neexistujúca stránka po prihlásení, napr. http://localhost:8080/neexistuje → 404
  (neprihláseného používateľa najprv presmeruje na prihlásenie)
- Vyradená pizza http://localhost:8080/pizza/funghi → 404
- Neplatný parameter http://localhost:8080/?tag=abc → 400

---

## Bezpečnosť a návrh (stručne)

- Prihlásenie cez session (Spring Security, formulár `/auth/login`), heslá uložené ako BCrypt hash.
- Prístup chránia pravidlá URL (`/customer/**`, `/cook/**`, `/courier/**`) aj `@PreAuthorize` v service vrstve.
  Vlastníctvo objednávok kontroluje bean `OrderPermission`.
- Všetky zmeny idú cez POST s CSRF tokenom. Formuláre sa viažu na DTO (`XxxForm`), nikdy priamo na entity.
- Cena objednávky sa počíta iba na serveri. Položky objednávky ukladajú kópiu názvu, veľkosti a ceny,
  objednávka kópiu mena, telefónu a adresy – staršie objednávky sa nezmenia ani po zmene cenníka či profilu.
- Pizze, veľkosti, ingrediencie a tagy sa nemažú, iba vyraďujú (soft delete cez `deleted_at`).
- Súbeh dvoch kuchárov pri preberaní tej istej objednávky stráži `@Version` (optimistické zamykanie).
- Bonusy: **Objednať znova** a **história stavov objednávky** (tabuľka `order_status_history`).
