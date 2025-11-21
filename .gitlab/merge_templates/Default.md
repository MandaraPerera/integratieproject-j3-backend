# Merge Request Review Checklist

> Deze checklist wordt ingevuld door de **reviewer**.
> Alle relevante items moeten afgevinkt zijn vóór er gemerged wordt.

---

## 1. Scope & context

- [ ] De MR beschrijving is duidelijk en verwijst naar de juiste issue(s) (`Closes #...`).
- [ ] De wijzigingen passen binnen de afgesproken architectuur / bounded contexts.

---

## 2. Git, branches & MR-instellingen

- [ ] Branch naam volgt de afspraken van het team.
- [ ] De juiste target branch is geselecteerd.
- [ ] Er zijn geen ongewenste merge commits of vreemde conflicts-oplossingen.
- [ ] Er zijn geen tijdelijke/binaire/gegenereerde bestanden mee gecommit (builds, logs, …).

---

## 3. Codekwaliteit

### 3.1 Leesbaarheid & structuur

- [ ] Code is begrijpelijk, volgt de team conventies en coding style.
- [ ] Namen van klassen, methodes, variabelen en packages zijn betekenisvol.
- [ ] Geen dode code, TODO’s of tijdelijke debug code (prints, breakpoints, …) achtergelaten.
- [ ] Complexe stukken code hebben waar nodig beknopte, nuttige comments.

### 3.2 Architectuur & domein

- [ ] Domeinlogica zit in de juiste laag (geen business logic in controllers of UI).
- [ ] Boundaries tussen modules/bounded contexts worden gerespecteerd.
- [ ] Nieuwe publieke API’s (REST endpoints, events, …) zijn coherent met bestaande API’s.
- [ ] Eventuele wijzigingen aan domeinmodel zijn consistent en doordacht.

---

## 4. Tests & CI

### 4.1 Unit- en integratietests

- [ ] Er zijn relevante unit- en/of integratietests toegevoegd of bijgewerkt.
- [ ] Tests dekken zowel success- als faalscenario’s (happy & unhappy path).
- [ ] Tests lopen lokaal succesvol.

### 4.2 CI/CD-pipeline

- [ ] De pipeline is volledig groen (build, tests, code quality, …).
- [ ] Eventuele testcontainers / integratietests met databank draaien correct.
- [ ] Er zijn geen warnings of errors in de pipeline die genegeerd worden.

---

## 5. Functionele controle

- [ ] De acceptatiecriteria van de gekoppelde user story zijn afgedekt.
- [ ] Edge cases (lege input, foutieve input, timeouts, …) zijn afdoende behandeld.
- [ ] Voor breaking changes is er duidelijk afgesproken migratie- of fallback-gedrag.

---

## 6. Security, performance & robustness

- [ ] Authenticatie en autorisatie zijn correct toegepast (Keycloak / tokens / roles).
- [ ] Er worden geen gevoelige gegevens gelogd of naar de client gestuurd.
- [ ] Input validatie en foutafhandeling zijn aanwezig en correct.
- [ ] Er zijn geen duidelijke performanceproblemen (onnodige queries, loops, chatty API’s, …).

---

## 7. Logging, monitoring & observability

- [ ] Log statements zijn informatief, niet te lawaaierig en volgen de logging conventie.
- [ ] Belangrijke paden en fouten worden gelogd op het juiste niveau.
- [ ] Eventuele nieuwe health- of monitoring endpoints zijn gedocumenteerd.

---

## 8. Documentatie

- [ ] Relevante documentatie is bijgewerkt (vb README).
- [ ] Interfacewijzigingen (REST, events, messages) zijn gecommuniceerd naar de relevante teams.
- [ ] Eventuele breaking changes zijn duidelijk gedocumenteerd in release notes / MR beschrijving.

---

## 9. Beslissing reviewer

- [ ] **Goedgekeurd** – alles OK, klaar om te mergen.
- [ ] **Goedgekeurd, maar met kleine opmerkingen** – opmerkingen zijn niet-blocking.
- [ ] **Wijzigingen vereist** – merk de MR aan als “Changes requested” en som de blocking punten hieronder op.

### Opmerkingen / feedback

- …
- …
- …
