# Character catalogue

The initial collection is the owner's agreed list. It is cross-checked against `EpicTrumpCatalogue.characters` and `EpicTrumpCatalogueTest`: 100 catalogue entries, 50 per epic, unique generated IDs and unique name/epic pairs. Names below preserve the supplied grouping and spelling. The runtime catalogue source remains `app/src/main/java/com/epictrump/app/data/EpicTrumpCatalogue.kt`.

## Ramayana (50)

1. Rama
2. Sita
3. Lakshmana
4. Bharata
5. Shatrughna
6. Hanuman
7. Ravana
8. Lava
9. Dasharatha
10. Kaikeyi
11. Kausalya
12. Sumitra
13. Janaka
14. Urmila
15. Mandavi
16. Shrutakirti
17. Vibhishana
18. Kumbhakarna
19. Indrajit
20. Surpanakha
21. Maricha
22. Subahu
23. Tataka
24. Jatayu
25. Sampati
26. Sugriva
27. Vali
28. Angada
29. Jambavan
30. Nala
31. Nila
32. Tara
33. Ruma
34. Akampana
35. Prahasta
36. Atikaya
37. Trishira
38. Devantaka
39. Narantaka
40. Ahiravana
41. Shabari
42. Ahalya
43. Vishwamitra
44. Vashistha
45. Agastya
46. Parashurama
47. Guha
48. Valmiki
49. Sumantra
50. Trijata

## Mahabharata (50)

1. Krishna
2. Arjuna
3. Karna
4. Bhima
5. Yudhishthira
6. Nakula
7. Sahadeva
8. Duryodhana
9. Dushasana
10. Bhishma
11. Dronacharya
12. Ashwatthama
13. Kripacharya
14. Shakuni
15. Gandhari
16. Dhritarashtra
17. Kunti
18. Madri
19. Draupadi
20. Subhadra
21. Abhimanyu
22. Ghatotkacha
23. Vidura
24. Pandu
25. Shantanu
26. Satyavati
27. Vyasa
28. Balarama
29. Satyaki
30. Kritavarma
31. Jayadratha
32. Shalya
33. Shikhandi
34. Dhrishtadyumna
35. Dhrishtaketu
36. Virata
37. Uttara
38. Ganga
39. Hidimbi
40. Hidimba
41. Barbarika
42. Ekalavya
43. Jarasandha
44. Shishupala
45. Rukmini
46. Devaki
47. Vasudeva
48. Ugrasena
49. Sanjaya
50. Yuyutsu

## Data status

Names and epic grouping are agreed initial collection data. IDs are generated as `<lowercase epic>_<lowercase name slug>` and artwork paths as `cards/<id>.webp`. Rank and all six attribute values remain unset in the production catalogue. The approved global Rank range is 1–100; assignments remain pending, so the catalogue validator reports missing values without filling them in. All 100 characters have separate review-only proposed Ranks and story justifications in the [machine-readable ranking dataset](global_ranking_proposals.json) and [readable review table](global_ranking_proposals.md); every proposal is `OWNER_REVIEW_REQUIRED`. The seven-character benchmark preserves its relative order. Demo ranks are synthetic and stable by character ID. No artwork is supplied. See [catalogue format](../CARD_CATALOGUE_FORMAT.md), [attributes](ATTRIBUTE_SYSTEM.md), and [artwork manifest](ARTWORK_MANIFEST.md).

## Scoring and visual asset status
The list and grouping remain the agreed 50 Ramayana / 50 Mahabharata names. Runtime Rank and attribute values remain unset. All 100 proposed story-based Ranks and evidence records are separate and require owner review; attribute scoring remains a separate seven-character benchmark with the remaining 93 unscored. See [Rank proposals](global_ranking_proposals.md) and [scoring methodology](../ATTRIBUTE_SCORING_METHODOLOGY.md). Artwork paths are mapped for all 100, but actual image count is 0; see [manifest](ARTWORK_MANIFEST.md) and [prompts](CHARACTER_ARTWORK_PROMPTS.md).
