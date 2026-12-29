-- Polish as an app language: its own name columns, filled where a Polish commander would say a Polish word.
--
-- Like Italian and Ukrainian, Polish has no game client, so these names are ours and serve input: the commander asks
-- in Polish and hears the name their game client shows. Every material is named. A rare good known by its proper name
-- (Lavian Brandy) is left empty, and readers fall back to the English name. EDDI has no Polish either, so there is no
-- community column.

ALTER TABLE material_names
    ADD COLUMN name_pl TEXT;
ALTER TABLE commodities
    ADD COLUMN commodity_pl TEXT;
ALTER TABLE sub_system
    ADD COLUMN label_pl TEXT;

UPDATE material_names
SET name_pl = 'Przechwycone szyfratory adaptacyjne'
WHERE symbol = 'adaptiveencryptors';
UPDATE material_names
SET name_pl = 'Dane z obelisku – wzór alfa'
WHERE symbol = 'ancientbiologicaldata';
UPDATE material_names
SET name_pl = 'Dane z obelisku – wzór beta'
WHERE symbol = 'ancientculturaldata';
UPDATE material_names
SET name_pl = 'Dane z obelisku – wzór gamma'
WHERE symbol = 'ancienthistoricaldata';
UPDATE material_names
SET name_pl = 'Dane z obelisku – wzór delta'
WHERE symbol = 'ancientlanguagedata';
UPDATE material_names
SET name_pl = 'Dane z obelisku – wzór epsilon'
WHERE symbol = 'ancienttechnologicaldata';
UPDATE material_names
SET name_pl = 'Antymon'
WHERE symbol = 'antimony';
UPDATE material_names
SET name_pl = 'Nieregularne dane emisji'
WHERE symbol = 'archivedemissiondata';
UPDATE material_names
SET name_pl = 'Arsen'
WHERE symbol = 'arsenic';
UPDATE material_names
SET name_pl = 'Podstawowe przewodniki'
WHERE symbol = 'basicconductors';
UPDATE material_names
SET name_pl = 'Przewodniki biotechnologiczne'
WHERE symbol = 'biotechconductors';
UPDATE material_names
SET name_pl = 'Bor'
WHERE symbol = 'boron';
UPDATE material_names
SET name_pl = 'Anomalne zbiorcze dane skanowania'
WHERE symbol = 'bulkscandata';
UPDATE material_names
SET name_pl = 'Kadm'
WHERE symbol = 'cadmium';
UPDATE material_names
SET name_pl = 'Węgiel'
WHERE symbol = 'carbon';
UPDATE material_names
SET name_pl = 'Destylarnia chemiczna'
WHERE symbol = 'chemicaldistillery';
UPDATE material_names
SET name_pl = 'Manipulatory chemiczne'
WHERE symbol = 'chemicalmanipulators';
UPDATE material_names
SET name_pl = 'Procesory chemiczne'
WHERE symbol = 'chemicalprocessors';
UPDATE material_names
SET name_pl = 'Zbiorniki chemiczne'
WHERE symbol = 'chemicalstorageunits';
UPDATE material_names
SET name_pl = 'Chrom'
WHERE symbol = 'chromium';
UPDATE material_names
SET name_pl = 'Tajny fragment skanu'
WHERE symbol = 'classifiedscandata';
UPDATE material_names
SET name_pl = 'Kompozyty zwarte'
WHERE symbol = 'compactcomposites';
UPDATE material_names
SET name_pl = 'Nietypowe zwarte dane emisji'
WHERE symbol = 'compactemissionsdata';
UPDATE material_names
SET name_pl = 'Osłony złożone'
WHERE symbol = 'compoundshielding';
UPDATE material_names
SET name_pl = 'Ceramika przewodząca'
WHERE symbol = 'conductiveceramics';
UPDATE material_names
SET name_pl = 'Komponenty przewodzące'
WHERE symbol = 'conductivecomponents';
UPDATE material_names
SET name_pl = 'Polimery przewodzące'
WHERE symbol = 'conductivepolymers';
UPDATE material_names
SET name_pl = 'Komponenty konfigurowalne'
WHERE symbol = 'configurablecomponents';
UPDATE material_names
SET name_pl = 'Zmodyfikowane oprogramowanie konsumenckie'
WHERE symbol = 'consumerfirmware';
UPDATE material_names
SET name_pl = 'Odłamki kryształów'
WHERE symbol = 'crystalshards';
UPDATE material_names
SET name_pl = 'Wydobyte wyjątki śladu'
WHERE symbol = 'dataminedwake';
UPDATE material_names
SET name_pl = 'Odkodowane dane emisji'
WHERE symbol = 'decodedemissiondata';
UPDATE material_names
SET name_pl = 'Atypowe echa zakłóconego śladu'
WHERE symbol = 'disruptedwakeechoes';
UPDATE material_names
SET name_pl = 'Matryce elektrochemiczne'
WHERE symbol = 'electrochemicalarrays';
UPDATE material_names
SET name_pl = 'Zmodyfikowane oprogramowanie wbudowane'
WHERE symbol = 'embeddedfirmware';
UPDATE material_names
SET name_pl = 'Nieoczekiwane dane emisji'
WHERE symbol = 'emissiondata';
UPDATE material_names
SET name_pl = 'Rozbieżne dane skanowania'
WHERE symbol = 'encodedscandata';
UPDATE material_names
SET name_pl = 'Nietypowe zaszyfrowane pliki'
WHERE symbol = 'encryptedfiles';
UPDATE material_names
SET name_pl = 'Atypowe archiwa szyfrowania'
WHERE symbol = 'encryptionarchives';
UPDATE material_names
SET name_pl = 'Oznaczone kody szyfrowania'
WHERE symbol = 'encryptioncodes';
UPDATE material_names
SET name_pl = 'Wyborne kryształy skupiające'
WHERE symbol = 'exquisitefocuscrystals';
UPDATE material_names
SET name_pl = 'Kompozyty Core Dynamics'
WHERE symbol = 'fedcorecomposites';
UPDATE material_names
SET name_pl = 'Kompozyty zastrzeżone'
WHERE symbol = 'fedproprietarycomposites';
UPDATE material_names
SET name_pl = 'Kompozyty włókniste'
WHERE symbol = 'filamentcomposites';
UPDATE material_names
SET name_pl = 'Kryształy skupiające'
WHERE symbol = 'focuscrystals';
UPDATE material_names
SET name_pl = 'Anomalna telemetria FSD'
WHERE symbol = 'fsdtelemetry';
UPDATE material_names
SET name_pl = 'Stopy galwanizacyjne'
WHERE symbol = 'galvanisingalloys';
UPDATE material_names
SET name_pl = 'German'
WHERE symbol = 'germanium';
UPDATE material_names
SET name_pl = 'Rezystory siatkowe'
WHERE symbol = 'gridresistors';
UPDATE material_names
SET name_pl = 'Fragment schematu modułu Strażników'
WHERE symbol = 'guardian_moduleblueprint';
UPDATE material_names
SET name_pl = 'Ogniwo energetyczne Strażników'
WHERE symbol = 'guardian_powercell';
UPDATE material_names
SET name_pl = 'Przewód energetyczny Strażników'
WHERE symbol = 'guardian_powerconduit';
UPDATE material_names
SET name_pl = 'Części broni wartownika Strażników'
WHERE symbol = 'guardian_sentinel_weaponparts';
UPDATE material_names
SET name_pl = 'Szczątki konstrukcji Strażników'
WHERE symbol = 'guardian_sentinel_wreckagecomponents';
UPDATE material_names
SET name_pl = 'Komponent technologii Strażników'
WHERE symbol = 'guardian_techcomponent';
UPDATE material_names
SET name_pl = 'Fragment schematu statku Strażników'
WHERE symbol = 'guardian_vesselblueprint';
UPDATE material_names
SET name_pl = 'Fragment schematu broni Strażników'
WHERE symbol = 'guardian_weaponblueprint';
UPDATE material_names
SET name_pl = 'Okablowanie przewodzące ciepło'
WHERE symbol = 'heatconductionwiring';
UPDATE material_names
SET name_pl = 'Płyta rozpraszająca ciepło'
WHERE symbol = 'heatdispersionplate';
UPDATE material_names
SET name_pl = 'Wymienniki ciepła'
WHERE symbol = 'heatexchangers';
UPDATE material_names
SET name_pl = 'Ceramika żaroodporna'
WHERE symbol = 'heatresistantceramics';
UPDATE material_names
SET name_pl = 'Łopatki cieplne'
WHERE symbol = 'heatvanes';
UPDATE material_names
SET name_pl = 'Kompozyty o wysokiej gęstości'
WHERE symbol = 'highdensitycomposites';
UPDATE material_names
SET name_pl = 'Kondensatory hybrydowe'
WHERE symbol = 'hybridcapacitors';
UPDATE material_names
SET name_pl = 'Ekscentryczne trajektorie hiperprzestrzenne'
WHERE symbol = 'hyperspacetrajectories';
UPDATE material_names
SET name_pl = 'Osłony imperialne'
WHERE symbol = 'imperialshielding';
UPDATE material_names
SET name_pl = 'Komponenty prowizoryczne'
WHERE symbol = 'improvisedcomponents';
UPDATE material_names
SET name_pl = 'Złamane oprogramowanie przemysłowe'
WHERE symbol = 'industrialfirmware';
UPDATE material_names
SET name_pl = 'Żelazo'
WHERE symbol = 'iron';
UPDATE material_names
SET name_pl = 'Ołów'
WHERE symbol = 'lead';
UPDATE material_names
SET name_pl = 'Specjalistyczne przestarzałe oprogramowanie'
WHERE symbol = 'legacyfirmware';
UPDATE material_names
SET name_pl = 'Mangan'
WHERE symbol = 'manganese';
UPDATE material_names
SET name_pl = 'Komponenty mechaniczne'
WHERE symbol = 'mechanicalcomponents';
UPDATE material_names
SET name_pl = 'Sprzęt mechaniczny'
WHERE symbol = 'mechanicalequipment';
UPDATE material_names
SET name_pl = 'Złom mechaniczny'
WHERE symbol = 'mechanicalscrap';
UPDATE material_names
SET name_pl = 'Rtęć'
WHERE symbol = 'mercury';
UPDATE material_names
SET name_pl = 'Stopy klasy wojskowej'
WHERE symbol = 'militarygradealloys';
UPDATE material_names
SET name_pl = 'Superkondensatory wojskowe'
WHERE symbol = 'militarysupercapacitors';
UPDATE material_names
SET name_pl = 'Molibden'
WHERE symbol = 'molybdenum';
UPDATE material_names
SET name_pl = 'Nikiel'
WHERE symbol = 'nickel';
UPDATE material_names
SET name_pl = 'Niob'
WHERE symbol = 'niobium';
UPDATE material_names
SET name_pl = 'Izolatory farmaceutyczne'
WHERE symbol = 'pharmaceuticalisolators';
UPDATE material_names
SET name_pl = 'Stopy fazowe'
WHERE symbol = 'phasealloys';
UPDATE material_names
SET name_pl = 'Fosfor'
WHERE symbol = 'phosphorus';
UPDATE material_names
SET name_pl = 'Polon'
WHERE symbol = 'polonium';
UPDATE material_names
SET name_pl = 'Kondensatory polimerowe'
WHERE symbol = 'polymercapacitors';
UPDATE material_names
SET name_pl = 'Stopy wydzieleniowe'
WHERE symbol = 'precipitatedalloys';
UPDATE material_names
SET name_pl = 'Protoradiatory ciepła'
WHERE symbol = 'protoheatradiators';
UPDATE material_names
SET name_pl = 'Protostopy lekkie'
WHERE symbol = 'protolightalloys';
UPDATE material_names
SET name_pl = 'Protostopy radiolityczne'
WHERE symbol = 'protoradiolicalloys';
UPDATE material_names
SET name_pl = 'Oczyszczone kryształy skupiające'
WHERE symbol = 'refinedfocuscrystals';
UPDATE material_names
SET name_pl = 'Ren'
WHERE symbol = 'rhenium';
UPDATE material_names
SET name_pl = 'Ruten'
WHERE symbol = 'ruthenium';
UPDATE material_names
SET name_pl = 'Stopy z odzysku'
WHERE symbol = 'salvagedalloys';
UPDATE material_names
SET name_pl = 'Niezidentyfikowane archiwa skanów'
WHERE symbol = 'scanarchives';
UPDATE material_names
SET name_pl = 'Tajne banki danych skanów'
WHERE symbol = 'scandatabanks';
UPDATE material_names
SET name_pl = 'Wyjątkowe zaszyfrowane dane emisji'
WHERE symbol = 'scrambledemissiondata';
UPDATE material_names
SET name_pl = 'Łatka oprogramowania zabezpieczającego'
WHERE symbol = 'securityfirmware';
UPDATE material_names
SET name_pl = 'Selen'
WHERE symbol = 'selenium';
UPDATE material_names
SET name_pl = 'Zniekształcone nagrania cyklu tarcz'
WHERE symbol = 'shieldcyclerecordings';
UPDATE material_names
SET name_pl = 'Nietypowe skany tarcz'
WHERE symbol = 'shielddensityreports';
UPDATE material_names
SET name_pl = 'Emitery tarcz'
WHERE symbol = 'shieldemitters';
UPDATE material_names
SET name_pl = 'Osobliwe dane częstotliwości tarcz'
WHERE symbol = 'shieldfrequencydata';
UPDATE material_names
SET name_pl = 'Czujniki osłon'
WHERE symbol = 'shieldingsensors';
UPDATE material_names
SET name_pl = 'Odbiegająca analiza wzorca tarcz'
WHERE symbol = 'shieldpatternanalysis';
UPDATE material_names
SET name_pl = 'Niespójna analiza pochłaniania tarcz'
WHERE symbol = 'shieldsoakanalysis';
UPDATE material_names
SET name_pl = 'Siarka'
WHERE symbol = 'sulphur';
UPDATE material_names
SET name_pl = 'Otwarte klucze symetryczne'
WHERE symbol = 'symmetrickeys';
UPDATE material_names
SET name_pl = 'Technet'
WHERE symbol = 'technetium';
UPDATE material_names
SET name_pl = 'Tellur'
WHERE symbol = 'tellurium';
UPDATE material_names
SET name_pl = 'Stopy hartowane'
WHERE symbol = 'temperedalloys';
UPDATE material_names
SET name_pl = 'Próbka wystawiona na ciepło'
WHERE symbol = 'tg_abrasion01';
UPDATE material_names
SET name_pl = 'Pozostałość błony fazowej'
WHERE symbol = 'tg_abrasion02';
UPDATE material_names
SET name_pl = 'Utwardzone fragmenty powierzchni'
WHERE symbol = 'tg_abrasion03';
UPDATE material_names
SET name_pl = 'Przewody biomechaniczne'
WHERE symbol = 'tg_biomechanicalconduits';
UPDATE material_names
SET name_pl = 'Żrący kryształ'
WHERE symbol = 'tg_causticcrystal';
UPDATE material_names
SET name_pl = 'Mechanizmy korozyjne'
WHERE symbol = 'tg_causticgeneratorparts';
UPDATE material_names
SET name_pl = 'Żrący odłamek'
WHERE symbol = 'tg_causticshard';
UPDATE material_names
SET name_pl = 'Dane o składzie materiałów Thargoidów'
WHERE symbol = 'tg_compositiondata';
UPDATE material_names
SET name_pl = 'Telemetria przechwycenia Thargoidów'
WHERE symbol = 'tg_interdictiondata';
UPDATE material_names
SET name_pl = 'Elementy napędu'
WHERE symbol = 'tg_propulsionelement';
UPDATE material_names
SET name_pl = 'Dane o pozostałościach Thargoidów'
WHERE symbol = 'tg_residuedata';
UPDATE material_names
SET name_pl = 'Dane lotu statku'
WHERE symbol = 'tg_shipflightdata';
UPDATE material_names
SET name_pl = 'Dane systemów statku'
WHERE symbol = 'tg_shipsystemsdata';
UPDATE material_names
SET name_pl = 'Analiza potężnego skoku energii'
WHERE symbol = 'tg_shutdowndata';
UPDATE material_names
SET name_pl = 'Dane strukturalne Thargoidów'
WHERE symbol = 'tg_structuraldata';
UPDATE material_names
SET name_pl = 'Części broni'
WHERE symbol = 'tg_weaponparts';
UPDATE material_names
SET name_pl = 'Szczątki konstrukcji'
WHERE symbol = 'tg_wreckagecomponents';
UPDATE material_names
SET name_pl = 'Stopy termiczne'
WHERE symbol = 'thermicalloys';
UPDATE material_names
SET name_pl = 'Cyna'
WHERE symbol = 'tin';
UPDATE material_names
SET name_pl = 'Wolfram'
WHERE symbol = 'tungsten';
UPDATE material_names
SET name_pl = 'Wadliwe kryształy skupiające'
WHERE symbol = 'uncutfocuscrystals';
UPDATE material_names
SET name_pl = 'Nieznane'
WHERE symbol = 'unknown';
UPDATE material_names
SET name_pl = 'Pancerz Thargoidów'
WHERE symbol = 'unknowncarapace';
UPDATE material_names
SET name_pl = 'Taktyczny układ rdzenia'
WHERE symbol = 'unknowncorechip';
UPDATE material_names
SET name_pl = 'Ogniwo energetyczne Thargoidów'
WHERE symbol = 'unknownenergycell';
UPDATE material_names
SET name_pl = 'Fragment sensora'
WHERE symbol = 'unknownenergysource';
UPDATE material_names
SET name_pl = 'Obwody organiczne Thargoidów'
WHERE symbol = 'unknownorganiccircuitry';
UPDATE material_names
SET name_pl = 'Sygnatura statku Thargoidów'
WHERE symbol = 'unknownshipsignature';
UPDATE material_names
SET name_pl = 'Komponenty technologiczne Thargoidów'
WHERE symbol = 'unknowntechnologycomponents';
UPDATE material_names
SET name_pl = 'Dane śladu Thargoidów'
WHERE symbol = 'unknownwakedata';
UPDATE material_names
SET name_pl = 'Wanad'
WHERE symbol = 'vanadium';
UPDATE material_names
SET name_pl = 'Dziwne rozwiązania śladu'
WHERE symbol = 'wakesolutions';
UPDATE material_names
SET name_pl = 'Zużyte emitery tarcz'
WHERE symbol = 'wornshieldemitters';
UPDATE material_names
SET name_pl = 'Itr'
WHERE symbol = 'yttrium';
UPDATE material_names
SET name_pl = 'Cynk'
WHERE symbol = 'zinc';
UPDATE material_names
SET name_pl = 'Cyrkon'
WHERE symbol = 'zirconium';
UPDATE commodities
SET commodity_pl = 'Zaawansowane katalizatory'
WHERE symbol = 'AdvancedCatalysers';
UPDATE commodities
SET commodity_pl = 'Zaawansowane leki'
WHERE symbol = 'AdvancedMedicines';
UPDATE commodities
SET commodity_pl = 'Prototypy ultrakompaktowych procesorów'
WHERE symbol = 'Advert1';
UPDATE commodities
SET commodity_pl = 'Leki rolnicze'
WHERE symbol = 'AgriculturalMedicines';
UPDATE commodities
SET commodity_pl = 'Środek agronomiczny'
WHERE symbol = 'AgronomicTreatment';
UPDATE commodities
SET commodity_pl = 'Relikty SI'
WHERE symbol = 'AiRelics';
UPDATE commodities
SET commodity_pl = 'Aleksandryt'
WHERE symbol = 'Alexandrite';
UPDATE commodities
SET commodity_pl = 'Algi'
WHERE symbol = 'Algae';
UPDATE commodities
SET commodity_pl = 'Skórzaste jaja'
WHERE symbol = 'AlienEggs';
UPDATE commodities
SET commodity_pl = 'Aluminium'
WHERE symbol = 'Aluminium';
UPDATE commodities
SET commodity_pl = 'Szkatuła Strażników'
WHERE symbol = 'AncientCasket';
UPDATE commodities
SET commodity_pl = 'Starożytny klucz Strażników'
WHERE symbol = 'AncientKey';
UPDATE commodities
SET commodity_pl = 'Kula Strażników'
WHERE symbol = 'AncientOrb';
UPDATE commodities
SET commodity_pl = 'Relikt Strażników'
WHERE symbol = 'AncientRelic';
UPDATE commodities
SET commodity_pl = 'Niesklasyfikowany relikt'
WHERE symbol = 'AncientRelicTG';
UPDATE commodities
SET commodity_pl = 'Tablica Strażników'
WHERE symbol = 'AncientTablet';
UPDATE commodities
SET commodity_pl = 'Totem Strażników'
WHERE symbol = 'AncientTotem';
UPDATE commodities
SET commodity_pl = 'Urna Strażników'
WHERE symbol = 'AncientUrn';
UPDATE commodities
SET commodity_pl = 'Monitory zwierząt'
WHERE symbol = 'AnimalMonitors';
UPDATE commodities
SET commodity_pl = 'Mięso zwierzęce'
WHERE symbol = 'Animalmeat';
UPDATE commodities
SET commodity_pl = 'Zasobnik antymaterii'
WHERE symbol = 'AntimatterContainmentUnit';
UPDATE commodities
SET commodity_pl = 'Zabytkowa biżuteria'
WHERE symbol = 'AntiqueJewellery';
UPDATE commodities
SET commodity_pl = 'Antyki'
WHERE symbol = 'Antiquities';
UPDATE commodities
SET commodity_pl = 'Systemy akwaponiczne'
WHERE symbol = 'AquaponicSystems';
UPDATE commodities
SET commodity_pl = 'Silniki przegubowe'
WHERE symbol = 'ArticulationMotors';
UPDATE commodities
SET commodity_pl = 'Plany szturmu'
WHERE symbol = 'AssaultPlans';
UPDATE commodities
SET commodity_pl = 'Procesory atmosferyczne'
WHERE symbol = 'AtmosphericExtractors';
UPDATE commodities
SET commodity_pl = 'Autofabrykatory'
WHERE symbol = 'AutoFabricators';
UPDATE commodities
SET commodity_pl = 'Podstawowe leki'
WHERE symbol = 'BasicMedicines';
UPDATE commodities
SET commodity_pl = 'Narkotyki'
WHERE symbol = 'BasicNarcotics';
UPDATE commodities
SET commodity_pl = 'Broń bojowa'
WHERE symbol = 'BattleWeapons';
UPDATE commodities
SET commodity_pl = 'Boksyt'
WHERE symbol = 'Bauxite';
UPDATE commodities
SET commodity_pl = 'Piwo'
WHERE symbol = 'Beer';
UPDATE commodities
SET commodity_pl = 'Benitoit'
WHERE symbol = 'Benitoite';
UPDATE commodities
SET commodity_pl = 'Bertrandyt'
WHERE symbol = 'Bertrandite';
UPDATE commodities
SET commodity_pl = 'Beryl'
WHERE symbol = 'Beryllium';
UPDATE commodities
SET commodity_pl = 'Porosty bioredukujące'
WHERE symbol = 'BioReducingLichen';
UPDATE commodities
SET commodity_pl = 'Bioodpady'
WHERE symbol = 'Biowaste';
UPDATE commodities
SET commodity_pl = 'Bizmut'
WHERE symbol = 'Bismuth';
UPDATE commodities
SET commodity_pl = 'Lazurowe mleko'
WHERE symbol = 'BlueMilk';
UPDATE commodities
SET commodity_pl = 'Alkohol z przemytu'
WHERE symbol = 'BootlegLiquor';
UPDATE commodities
SET commodity_pl = 'Bromellit'
WHERE symbol = 'Bromellite';
UPDATE commodities
SET commodity_pl = 'Fabrykatory budowlane'
WHERE symbol = 'BuildingFabricators';
UPDATE commodities
SET commodity_pl = 'Kompozyt CMM'
WHERE symbol = 'CMMComposite';
UPDATE commodities
SET commodity_pl = 'Kompozyty ceramiczne'
WHERE symbol = 'CeramicComposites';
UPDATE commodities
SET commodity_pl = 'Odpady chemiczne'
WHERE symbol = 'ChemicalWaste';
UPDATE commodities
SET commodity_pl = 'Tajny sprzęt eksperymentalny'
WHERE symbol = 'ClassifiedExperimentalEquipment';
UPDATE commodities
SET commodity_pl = 'Odzież'
WHERE symbol = 'Clothing';
UPDATE commodities
SET commodity_pl = 'Kobalt'
WHERE symbol = 'Cobalt';
UPDATE commodities
SET commodity_pl = 'Kawa'
WHERE symbol = 'Coffee';
UPDATE commodities
SET commodity_pl = 'Koltan'
WHERE symbol = 'Coltan';
UPDATE commodities
SET commodity_pl = 'Stabilizatory bojowe'
WHERE symbol = 'CombatStabilisers';
UPDATE commodities
SET commodity_pl = 'Próbki handlowe'
WHERE symbol = 'ComercialSamples';
UPDATE commodities
SET commodity_pl = 'Podzespoły komputerowe'
WHERE symbol = 'ComputerComponents';
UPDATE commodities
SET commodity_pl = 'Tkaniny przewodzące'
WHERE symbol = 'ConductiveFabrics';
UPDATE commodities
SET commodity_pl = 'Elektronika użytkowa'
WHERE symbol = 'ConsumerTechnology';
UPDATE commodities
SET commodity_pl = 'Mikrotkane węże chłodzące'
WHERE symbol = 'CoolingHoses';
UPDATE commodities
SET commodity_pl = 'Miedź'
WHERE symbol = 'Copper';
UPDATE commodities
SET commodity_pl = 'Sok koralowy'
WHERE symbol = 'CoralSap';
UPDATE commodities
SET commodity_pl = 'Kombajny'
WHERE symbol = 'CropHarvesters';
UPDATE commodities
SET commodity_pl = 'Kriolit'
WHERE symbol = 'Cryolite';
UPDATE commodities
SET commodity_pl = 'Uszkodzona kapsuła ratunkowa'
WHERE symbol = 'DamagedEscapePod';
UPDATE commodities
SET commodity_pl = 'Rdzeń danych'
WHERE symbol = 'DataCore';
UPDATE commodities
SET commodity_pl = 'Czujnik diagnostyki sprzętu'
WHERE symbol = 'DiagnosticSensor';
UPDATE commodities
SET commodity_pl = 'Poczta dyplomatyczna'
WHERE symbol = 'DiplomaticBag';
UPDATE commodities
SET commodity_pl = 'Sprzęt domowy'
WHERE symbol = 'DomesticAppliances';
UPDATE commodities
SET commodity_pl = 'Limpety'
WHERE symbol = 'Drones';
UPDATE commodities
SET commodity_pl = 'Relikty z Ziemi'
WHERE symbol = 'EarthRelics';
UPDATE commodities
SET commodity_pl = 'Awaryjne ogniwa energetyczne'
WHERE symbol = 'EmergencyPowerCells';
UPDATE commodities
SET commodity_pl = 'Zaszyfrowany nośnik danych'
WHERE symbol = 'EncriptedDataStorage';
UPDATE commodities
SET commodity_pl = 'Zaszyfrowana korespondencja'
WHERE symbol = 'EncryptedCorrespondence';
UPDATE commodities
SET commodity_pl = 'Schron ewakuacyjny'
WHERE symbol = 'EvacuationShelter';
UPDATE commodities
SET commodity_pl = 'Kolektor wydechowy'
WHERE symbol = 'ExhaustManifold';
UPDATE commodities
SET commodity_pl = 'Materiały wybuchowe'
WHERE symbol = 'Explosives';
UPDATE commodities
SET commodity_pl = 'Ryby'
WHERE symbol = 'Fish';
UPDATE commodities
SET commodity_pl = 'Kartridże żywnościowe'
WHERE symbol = 'FoodCartridges';
UPDATE commodities
SET commodity_pl = 'Szczątki kopalne'
WHERE symbol = 'FossilRemnants';
UPDATE commodities
SET commodity_pl = 'Owoce i warzywa'
WHERE symbol = 'FruitAndVegetables';
UPDATE commodities
SET commodity_pl = 'Galaktyczny przewodnik turystyczny'
WHERE symbol = 'GalacticTravelGuide';
UPDATE commodities
SET commodity_pl = 'Gallit'
WHERE symbol = 'Gallite';
UPDATE commodities
SET commodity_pl = 'Gal'
WHERE symbol = 'Gallium';
UPDATE commodities
SET commodity_pl = 'Bank genów'
WHERE symbol = 'GeneBank';
UPDATE commodities
SET commodity_pl = 'Sprzęt geologiczny'
WHERE symbol = 'GeologicalEquipment';
UPDATE commodities
SET commodity_pl = 'Próbki geologiczne'
WHERE symbol = 'GeologicalSamples';
UPDATE commodities
SET commodity_pl = 'Złoto'
WHERE symbol = 'Gold';
UPDATE commodities
SET commodity_pl = 'Goslaryt'
WHERE symbol = 'Goslarite';
UPDATE commodities
SET commodity_pl = 'Zboże'
WHERE symbol = 'Grain';
UPDATE commodities
SET commodity_pl = 'Grandidieryt'
WHERE symbol = 'Grandidierite';
UPDATE commodities
SET commodity_pl = 'Amortyzator HN'
WHERE symbol = 'HNShockMount';
UPDATE commodities
SET commodity_pl = 'Hematyt'
WHERE symbol = 'Haematite';
UPDATE commodities
SET commodity_pl = 'Hafn 178'
WHERE symbol = 'Hafnium178';
UPDATE commodities
SET commodity_pl = 'Kombinezony ochronne'
WHERE symbol = 'HazardousEnvironmentSuits';
UPDATE commodities
SET commodity_pl = 'Łącznik radiatora'
WHERE symbol = 'HeatsinkInterlink';
UPDATE commodities
SET commodity_pl = 'Piece mikrobiologiczne'
WHERE symbol = 'HeliostaticFurnaces';
UPDATE commodities
SET commodity_pl = 'Zakładnicy'
WHERE symbol = 'Hostage';
UPDATE commodities
SET commodity_pl = 'Paliwo wodorowe'
WHERE symbol = 'HydrogenFuel';
UPDATE commodities
SET commodity_pl = 'Nadtlenek wodoru'
WHERE symbol = 'HydrogenPeroxide';
UPDATE commodities
SET commodity_pl = 'Niewolnicy imperialni'
WHERE symbol = 'ImperialSlaves';
UPDATE commodities
SET commodity_pl = 'Indyt'
WHERE symbol = 'Indite';
UPDATE commodities
SET commodity_pl = 'Ind'
WHERE symbol = 'Indium';
UPDATE commodities
SET commodity_pl = 'Membrana izolacyjna'
WHERE symbol = 'InsulatingMembrane';
UPDATE commodities
SET commodity_pl = 'Rozdzielacz jonów'
WHERE symbol = 'IonDistributor';
UPDATE commodities
SET commodity_pl = 'Jadeit'
WHERE symbol = 'Jadeite';
UPDATE commodities
SET commodity_pl = 'Miny lądowe'
WHERE symbol = 'Landmines';
UPDATE commodities
SET commodity_pl = 'Lantan'
WHERE symbol = 'Lanthanum';
UPDATE commodities
SET commodity_pl = 'Duży pakiet danych badawczych'
WHERE symbol = 'LargeExplorationDataCash';
UPDATE commodities
SET commodity_pl = 'Skóra'
WHERE symbol = 'Leather';
UPDATE commodities
SET commodity_pl = 'Lepidolit'
WHERE symbol = 'Lepidolite';
UPDATE commodities
SET commodity_pl = 'Ciekły tlen'
WHERE symbol = 'LiquidOxygen';
UPDATE commodities
SET commodity_pl = 'Alkohol'
WHERE symbol = 'Liquor';
UPDATE commodities
SET commodity_pl = 'Lit'
WHERE symbol = 'Lithium';
UPDATE commodities
SET commodity_pl = 'Wodorotlenek litu'
WHERE symbol = 'LithiumHydroxide';
UPDATE commodities
SET commodity_pl = 'Diamenty niskotemperaturowe'
WHERE symbol = 'LowTemperatureDiamond';
UPDATE commodities
SET commodity_pl = 'Błona mięczaka'
WHERE symbol = 'M3_TissueSample_Membrane';
UPDATE commodities
SET commodity_pl = 'Grzybnia mięczaka'
WHERE symbol = 'M3_TissueSample_Mycelium';
UPDATE commodities
SET commodity_pl = 'Zarodniki mięczaka'
WHERE symbol = 'M3_TissueSample_Spores';
UPDATE commodities
SET commodity_pl = 'Płyn mięczaka'
WHERE symbol = 'M_TissueSample_Fluid';
UPDATE commodities
SET commodity_pl = 'Tkanka mózgowa mięczaka'
WHERE symbol = 'M_TissueSample_Nerves';
UPDATE commodities
SET commodity_pl = 'Tkanka miękka mięczaka'
WHERE symbol = 'M_TissueSample_Soft';
UPDATE commodities
SET commodity_pl = 'Cewka emitera magnetycznego'
WHERE symbol = 'MagneticEmitterCoil';
UPDATE commodities
SET commodity_pl = 'Sprzęt morski'
WHERE symbol = 'MarineSupplies';
UPDATE commodities
SET commodity_pl = 'Medyczny sprzęt diagnostyczny'
WHERE symbol = 'MedicalDiagnosticEquipment';
UPDATE commodities
SET commodity_pl = 'Metastopy'
WHERE symbol = 'MetaAlloys';
UPDATE commodities
SET commodity_pl = 'Klatrat metanu'
WHERE symbol = 'MethaneClathrate';
UPDATE commodities
SET commodity_pl = 'Kryształy monohydratu metanolu'
WHERE symbol = 'MethanolMonohydrateCrystals';
UPDATE commodities
SET commodity_pl = 'Mikrokontrolery'
WHERE symbol = 'MicroControllers';
UPDATE commodities
SET commodity_pl = 'Tkaniny klasy wojskowej'
WHERE symbol = 'MilitaryGradeFabrics';
UPDATE commodities
SET commodity_pl = 'Dane wywiadu wojskowego'
WHERE symbol = 'MilitaryIntelligence';
UPDATE commodities
SET commodity_pl = 'Ekstraktory minerałów'
WHERE symbol = 'MineralExtractors';
UPDATE commodities
SET commodity_pl = 'Olej mineralny'
WHERE symbol = 'MineralOil';
UPDATE commodities
SET commodity_pl = 'Terminale modułowe'
WHERE symbol = 'ModularTerminals';
UPDATE commodities
SET commodity_pl = 'Moissanit'
WHERE symbol = 'Moissanite';
UPDATE commodities
SET commodity_pl = 'Monacyt'
WHERE symbol = 'Monazite';
UPDATE commodities
SET commodity_pl = 'Tomograf mionowy'
WHERE symbol = 'MuTomImager';
UPDATE commodities
SET commodity_pl = 'Musgravit'
WHERE symbol = 'Musgravite';
UPDATE commodities
SET commodity_pl = 'Tajemniczy idol'
WHERE symbol = 'MysteriousIdol';
UPDATE commodities
SET commodity_pl = 'Nanołamacze'
WHERE symbol = 'Nanobreakers';
UPDATE commodities
SET commodity_pl = 'Nanoleki'
WHERE symbol = 'Nanomedicines';
UPDATE commodities
SET commodity_pl = 'Tkaniny naturalne'
WHERE symbol = 'NaturalFabrics';
UPDATE commodities
SET commodity_pl = 'Izolacja z neotkaniny'
WHERE symbol = 'NeofabricInsulation';
UPDATE commodities
SET commodity_pl = 'Środki paralityczno-drgawkowe'
WHERE symbol = 'NerveAgents';
UPDATE commodities
SET commodity_pl = 'Broń nieśmiercionośna'
WHERE symbol = 'NonLethalWeapons';
UPDATE commodities
SET commodity_pl = 'Zajęta kapsuła ratunkowa'
WHERE symbol = 'OccupiedCryoPod';
UPDATE commodities
SET commodity_pl = 'Opal próżniowy'
WHERE symbol = 'Opal';
UPDATE commodities
SET commodity_pl = 'Osm'
WHERE symbol = 'Osmium';
UPDATE commodities
SET commodity_pl = 'Cząstki anomalii'
WHERE symbol = 'P_ParticulateSample';
UPDATE commodities
SET commodity_pl = 'Painit'
WHERE symbol = 'Painite';
UPDATE commodities
SET commodity_pl = 'Pallad'
WHERE symbol = 'Palladium';
UPDATE commodities
SET commodity_pl = 'Środki dopingujące'
WHERE symbol = 'PerformanceEnhancers';
UPDATE commodities
SET commodity_pl = 'Rzeczy osobiste'
WHERE symbol = 'PersonalEffects';
UPDATE commodities
SET commodity_pl = 'Prezenty osobiste'
WHERE symbol = 'PersonalGifts';
UPDATE commodities
SET commodity_pl = 'Broń osobista'
WHERE symbol = 'PersonalWeapons';
UPDATE commodities
SET commodity_pl = 'Pestycydy'
WHERE symbol = 'Pesticides';
UPDATE commodities
SET commodity_pl = 'Platyna'
WHERE symbol = 'Platinum';
UPDATE commodities
SET commodity_pl = 'Stop platyny'
WHERE symbol = 'PlatinumAloy';
UPDATE commodities
SET commodity_pl = 'Więźniowie polityczni'
WHERE symbol = 'PoliticalPrisoner';
UPDATE commodities
SET commodity_pl = 'Polimery'
WHERE symbol = 'Polymers';
UPDATE commodities
SET commodity_pl = 'Przetwornica mocy'
WHERE symbol = 'PowerConverter';
UPDATE commodities
SET commodity_pl = 'Generatory prądu'
WHERE symbol = 'PowerGenerators';
UPDATE commodities
SET commodity_pl = 'Zespół sieci energetycznej'
WHERE symbol = 'PowerGridAssembly';
UPDATE commodities
SET commodity_pl = 'Szyna przesyłu energii'
WHERE symbol = 'PowerTransferConduits';
UPDATE commodities
SET commodity_pl = 'Prazeodym'
WHERE symbol = 'Praseodymium';
UPDATE commodities
SET commodity_pl = 'Kamienie szlachetne'
WHERE symbol = 'PreciousGems';
UPDATE commodities
SET commodity_pl = 'Komórki progenitorowe'
WHERE symbol = 'ProgenitorCells';
UPDATE commodities
SET commodity_pl = 'Zakazane materiały badawcze'
WHERE symbol = 'ProhibitedResearchMaterials';
UPDATE commodities
SET commodity_pl = 'Pirofyllit'
WHERE symbol = 'Pyrophyllite';
UPDATE commodities
SET commodity_pl = 'Przegroda antyradiacyjna'
WHERE symbol = 'RadiationBaffle';
UPDATE commodities
SET commodity_pl = 'Pancerz reaktywny'
WHERE symbol = 'ReactiveArmour';
UPDATE commodities
SET commodity_pl = 'Wzmocniona płyta montażowa'
WHERE symbol = 'ReinforcedMountingPlate';
UPDATE commodities
SET commodity_pl = 'Separatory rezonansowe'
WHERE symbol = 'ResonatingSeparators';
UPDATE commodities
SET commodity_pl = 'Rodplumsyt'
WHERE symbol = 'Rhodplumsite';
UPDATE commodities
SET commodity_pl = 'Robotyka'
WHERE symbol = 'Robotics';
UPDATE commodities
SET commodity_pl = 'Rutyl'
WHERE symbol = 'Rutile';
UPDATE commodities
SET commodity_pl = 'Tkanka zewnętrzna strąka'
WHERE symbol = 'S6_TissueSample_Cells';
UPDATE commodities
SET commodity_pl = 'Tkanka skorupy strąka'
WHERE symbol = 'S6_TissueSample_Coenosarc';
UPDATE commodities
SET commodity_pl = 'Mezoglea strąka'
WHERE symbol = 'S6_TissueSample_Mesoglea';
UPDATE commodities
SET commodity_pl = 'Tkanka strąka'
WHERE symbol = 'S9_TissueSample_Shell';
UPDATE commodities
SET commodity_pl = 'Pojemnik rdzenia SAP 8'
WHERE symbol = 'SAP8CoreContainer';
UPDATE commodities
SET commodity_pl = 'Tkanka rdzenia strąka'
WHERE symbol = 'S_TissueSample_Cells';
UPDATE commodities
SET commodity_pl = 'Tkanka powierzchniowa strąka'
WHERE symbol = 'S_TissueSample_Core';
UPDATE commodities
SET commodity_pl = 'Martwa tkanka strąka'
WHERE symbol = 'S_TissueSample_Surface';
UPDATE commodities
SET commodity_pl = 'Samar'
WHERE symbol = 'Samarium';
UPDATE commodities
SET commodity_pl = 'Badania naukowe'
WHERE symbol = 'ScientificResearch';
UPDATE commodities
SET commodity_pl = 'Próbki naukowe'
WHERE symbol = 'ScientificSamples';
UPDATE commodities
SET commodity_pl = 'Złom'
WHERE symbol = 'Scrap';
UPDATE commodities
SET commodity_pl = 'Półprzewodniki'
WHERE symbol = 'Semiconductors';
UPDATE commodities
SET commodity_pl = 'Serendibit'
WHERE symbol = 'Serendibite';
UPDATE commodities
SET commodity_pl = 'Srebro'
WHERE symbol = 'Silver';
UPDATE commodities
SET commodity_pl = 'Części skimmerów'
WHERE symbol = 'SkimerComponents';
UPDATE commodities
SET commodity_pl = 'Niewolnicy'
WHERE symbol = 'Slaves';
UPDATE commodities
SET commodity_pl = 'Mały pakiet danych badawczych'
WHERE symbol = 'SmallExplorationDataCash';
UPDATE commodities
SET commodity_pl = 'Relikty pionierów kosmosu'
WHERE symbol = 'SpacePioneerRelics';
UPDATE commodities
SET commodity_pl = 'Stal'
WHERE symbol = 'Steel';
UPDATE commodities
SET commodity_pl = 'Regulatory strukturalne'
WHERE symbol = 'StructuralRegulators';
UPDATE commodities
SET commodity_pl = 'Nadprzewodniki'
WHERE symbol = 'Superconductors';
UPDATE commodities
SET commodity_pl = 'Stabilizatory gruntu'
WHERE symbol = 'SurfaceStabilisers';
UPDATE commodities
SET commodity_pl = 'Sprzęt survivalowy'
WHERE symbol = 'SurvivalEquipment';
UPDATE commodities
SET commodity_pl = 'Tkaniny syntetyczne'
WHERE symbol = 'SyntheticFabrics';
UPDATE commodities
SET commodity_pl = 'Mięso syntetyczne'
WHERE symbol = 'SyntheticMeat';
UPDATE commodities
SET commodity_pl = 'Odczynniki syntetyczne'
WHERE symbol = 'SyntheticReagents';
UPDATE commodities
SET commodity_pl = 'Taaffeit'
WHERE symbol = 'Taaffeite';
UPDATE commodities
SET commodity_pl = 'Dane taktyczne'
WHERE symbol = 'TacticalData';
UPDATE commodities
SET commodity_pl = 'Tantal'
WHERE symbol = 'Tantalum';
UPDATE commodities
SET commodity_pl = 'Herbata'
WHERE symbol = 'Tea';
UPDATE commodities
SET commodity_pl = 'Zestaw telemetryczny'
WHERE symbol = 'TelemetrySuite';
UPDATE commodities
SET commodity_pl = 'Systemy użyźniania gleby'
WHERE symbol = 'TerrainEnrichmentSystems';
UPDATE commodities
SET commodity_pl = 'Tal'
WHERE symbol = 'Thallium';
UPDATE commodities
SET commodity_pl = 'Fragmenty kości'
WHERE symbol = 'ThargoidBoneFragments';
UPDATE commodities
SET commodity_pl = 'Okaz cysty'
WHERE symbol = 'ThargoidCystSpecimen';
UPDATE commodities
SET commodity_pl = 'Próbka żrącej tkanki Thargoidów'
WHERE symbol = 'ThargoidGeneratorTissueSample';
UPDATE commodities
SET commodity_pl = 'Serce Thargoida'
WHERE symbol = 'ThargoidHeart';
UPDATE commodities
SET commodity_pl = 'Próbka narządu'
WHERE symbol = 'ThargoidOrganSample';
UPDATE commodities
SET commodity_pl = 'Ksenobiologiczna kapsuła więzienna'
WHERE symbol = 'ThargoidPod';
UPDATE commodities
SET commodity_pl = 'Próbka tkanki zwiadowcy Thargoidów'
WHERE symbol = 'ThargoidScoutTissueSample';
UPDATE commodities
SET commodity_pl = 'Próbka tkanki Cyklopa Thargoidów'
WHERE symbol = 'ThargoidTissueSampleType1';
UPDATE commodities
SET commodity_pl = 'Próbka głębokiej tkanki paszczy Tytana'
WHERE symbol = 'ThargoidTissueSampleType10a';
UPDATE commodities
SET commodity_pl = 'Próbka tkanki paszczy Tytana'
WHERE symbol = 'ThargoidTissueSampleType10b';
UPDATE commodities
SET commodity_pl = 'Częściowa próbka tkanki paszczy Tytana'
WHERE symbol = 'ThargoidTissueSampleType10c';
UPDATE commodities
SET commodity_pl = 'Próbka tkanki Bazyliszka Thargoidów'
WHERE symbol = 'ThargoidTissueSampleType2';
UPDATE commodities
SET commodity_pl = 'Próbka tkanki Meduzy Thargoidów'
WHERE symbol = 'ThargoidTissueSampleType3';
UPDATE commodities
SET commodity_pl = 'Próbka tkanki Hydry Thargoidów'
WHERE symbol = 'ThargoidTissueSampleType4';
UPDATE commodities
SET commodity_pl = 'Próbka tkanki Orthrusa Thargoidów'
WHERE symbol = 'ThargoidTissueSampleType5';
UPDATE commodities
SET commodity_pl = 'Próbka tkanki Glaive Thargoidów'
WHERE symbol = 'ThargoidTissueSampleType6';
UPDATE commodities
SET commodity_pl = 'Próbka tkanki Scythe Thargoidów'
WHERE symbol = 'ThargoidTissueSampleType7';
UPDATE commodities
SET commodity_pl = 'Próbka głębokiej tkanki Tytana'
WHERE symbol = 'ThargoidTissueSampleType9a';
UPDATE commodities
SET commodity_pl = 'Próbka tkanki Tytana'
WHERE symbol = 'ThargoidTissueSampleType9b';
UPDATE commodities
SET commodity_pl = 'Częściowa próbka tkanki Tytana'
WHERE symbol = 'ThargoidTissueSampleType9c';
UPDATE commodities
SET commodity_pl = 'Komponent napędu Tytana'
WHERE symbol = 'ThargoidTitanDriveComponent';
UPDATE commodities
SET commodity_pl = 'Jednostki chłodzące'
WHERE symbol = 'ThermalCoolingUnits';
UPDATE commodities
SET commodity_pl = 'Tor'
WHERE symbol = 'Thorium';
UPDATE commodities
SET commodity_pl = 'Kapsuła czasu'
WHERE symbol = 'TimeCapsule';
UPDATE commodities
SET commodity_pl = 'Tytan'
WHERE symbol = 'Titanium';
UPDATE commodities
SET commodity_pl = 'Tytoń'
WHERE symbol = 'Tobacco';
UPDATE commodities
SET commodity_pl = 'Odpady toksyczne'
WHERE symbol = 'ToxicWaste';
UPDATE commodities
SET commodity_pl = 'Tryt'
WHERE symbol = 'Tritium';
UPDATE commodities
SET commodity_pl = 'Starożytny artefakt'
WHERE symbol = 'USSCargoAncientArtefact';
UPDATE commodities
SET commodity_pl = 'Czarna skrzynka'
WHERE symbol = 'USSCargoBlackBox';
UPDATE commodities
SET commodity_pl = 'Eksperymentalne chemikalia'
WHERE symbol = 'USSCargoExperimentalChemicals';
UPDATE commodities
SET commodity_pl = 'Plany wojskowe'
WHERE symbol = 'USSCargoMilitaryPlans';
UPDATE commodities
SET commodity_pl = 'Prototypowa technologia'
WHERE symbol = 'USSCargoPrototypeTech';
UPDATE commodities
SET commodity_pl = 'Rzadkie dzieła sztuki'
WHERE symbol = 'USSCargoRareArtwork';
UPDATE commodities
SET commodity_pl = 'Transmisje rebeliantów'
WHERE symbol = 'USSCargoRebelTransmissions';
UPDATE commodities
SET commodity_pl = 'Schematy techniczne'
WHERE symbol = 'USSCargoTechnicalBlueprints';
UPDATE commodities
SET commodity_pl = 'Dane handlowe'
WHERE symbol = 'USSCargoTradeData';
UPDATE commodities
SET commodity_pl = 'Czujnik Thargoidów'
WHERE symbol = 'UnknownArtifact';
UPDATE commodities
SET commodity_pl = 'Sonda Thargoidów'
WHERE symbol = 'UnknownArtifact2';
UPDATE commodities
SET commodity_pl = 'Łącznik Thargoidów'
WHERE symbol = 'UnknownArtifact3';
UPDATE commodities
SET commodity_pl = 'Materia biologiczna Thargoidów'
WHERE symbol = 'UnknownBiologicalMatter';
UPDATE commodities
SET commodity_pl = 'Nieczysty minerał z iglicy'
WHERE symbol = 'UnknownMineral';
UPDATE commodities
SET commodity_pl = 'Półrafinowany minerał z iglicy'
WHERE symbol = 'UnknownRefinedMineral';
UPDATE commodities
SET commodity_pl = 'Żywica Thargoidów'
WHERE symbol = 'UnknownResin';
UPDATE commodities
SET commodity_pl = 'Strzęp błony ochronnej'
WHERE symbol = 'UnknownSack';
UPDATE commodities
SET commodity_pl = 'Próbki technologii Thargoidów'
WHERE symbol = 'UnknownTechnologySamples';
UPDATE commodities
SET commodity_pl = 'Pusta kapsuła ratunkowa'
WHERE symbol = 'UnocuppiedEscapePod';
UPDATE commodities
SET commodity_pl = 'Niestabilny rdzeń danych'
WHERE symbol = 'UnstableDataCore';
UPDATE commodities
SET commodity_pl = 'Uraninit'
WHERE symbol = 'Uraninite';
UPDATE commodities
SET commodity_pl = 'Uran'
WHERE symbol = 'Uranium';
UPDATE commodities
SET commodity_pl = 'Woda'
WHERE symbol = 'Water';
UPDATE commodities
SET commodity_pl = 'Oczyszczacze wody'
WHERE symbol = 'WaterPurifiers';
UPDATE commodities
SET commodity_pl = 'Wino'
WHERE symbol = 'Wine';
UPDATE commodities
SET commodity_pl = 'Szczątki konstrukcji'
WHERE symbol = 'WreckageComponents';
UPDATE commodities
SET commodity_pl = 'Chemikalia'
WHERE commodity = 'Chemicals';
UPDATE commodities
SET commodity_pl = 'Legalne używki'
WHERE commodity = 'Legal Drugs';
UPDATE commodities
SET commodity_pl = 'Broń'
WHERE commodity = 'Weapons';
UPDATE commodities
SET commodity_pl = 'Biokapsuła Thargoidów'
WHERE commodity = 'Thargoid Bio-storage Capsule';
UPDATE commodities
SET commodity_pl = 'Przeterminowane towary'
WHERE commodity = 'Out Of Date Goods';
UPDATE commodities
SET commodity_pl = 'Nieznane'
WHERE commodity = 'Unknown';
UPDATE sub_system
SET label_pl = 'Laser ciągły'
WHERE machine_key = 'hpt_beamlaser';
UPDATE sub_system
SET label_pl = 'Działo'
WHERE machine_key = 'hpt_cannon';
UPDATE sub_system
SET label_pl = 'Kontroler limpetów zbierających'
WHERE machine_key = 'dronecontrol_collection';
UPDATE sub_system
SET label_pl = 'Elektroniczny środek przeciwdziałania'
WHERE machine_key = 'hpt_electroniccountermeasure';
UPDATE sub_system
SET label_pl = 'Łamacz luku'
WHERE machine_key = 'dronecontrol_resourcesiphon';
UPDATE sub_system
SET label_pl = 'Skaner ładunku'
WHERE machine_key = 'hpt_cargoscanner';
UPDATE sub_system
SET label_pl = 'Wyrzutnia rakiet'
WHERE machine_key = 'missilerack';
UPDATE sub_system
SET label_pl = 'Reaktor'
WHERE machine_key = 'int_powerplant';
UPDATE sub_system
SET label_pl = 'Wzmacniacz tarcz'
WHERE machine_key = 'hpt_shieldbooster';
UPDATE sub_system
SET label_pl = 'Wyrzutnia min'
WHERE machine_key = 'hpt_minelauncher';
UPDATE sub_system
SET label_pl = 'Radiator'
WHERE machine_key = 'hpt_heatsinklauncher';
UPDATE sub_system
SET label_pl = 'Wieżyczka obrony punktowej'
WHERE machine_key = 'hpt_plasmapointdefence';
UPDATE sub_system
SET label_pl = 'Napęd FSD'
WHERE machine_key = 'int_hyperdrive';
UPDATE sub_system
SET label_pl = 'Podtrzymywanie życia'
WHERE machine_key = 'int_lifesupport';
UPDATE sub_system
SET label_pl = 'Rozdzielacz mocy'
WHERE machine_key = 'int_powerdistributor';
UPDATE sub_system
SET label_pl = 'Generator tarcz'
WHERE machine_key = 'int_shieldgenerator';
UPDATE sub_system
SET label_pl = 'Bank ogniw tarcz'
WHERE machine_key = 'int_shieldcellbank';
UPDATE sub_system
SET label_pl = 'Rafineria'
WHERE machine_key = 'int_refinery';
UPDATE sub_system
SET label_pl = 'Luk ładunkowy'
WHERE machine_key = 'modularcargobaydoor';
UPDATE sub_system
SET label_pl = 'Silniki'
WHERE machine_key = 'ext_drive';
UPDATE sub_system
SET label_pl = 'Laser górniczy'
WHERE machine_key = 'hpt_mininglaser';
