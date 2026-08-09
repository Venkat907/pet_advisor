package com.pet.system.service;

import com.pet.system.model.Animal;
import com.pet.system.model.Disease;
import com.pet.system.model.Vaccination;
import com.pet.system.repository.AnimalRepository;
import com.pet.system.repository.DiseaseRepository;
import com.pet.system.repository.VaccinationRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    private final AnimalRepository animalRepository;
    private final DiseaseRepository diseaseRepository;
    private final VaccinationRepository vaccinationRepository;

    public DatabaseSeeder(AnimalRepository animalRepository, DiseaseRepository diseaseRepository,
                          VaccinationRepository vaccinationRepository) {
        this.animalRepository = animalRepository;
        this.diseaseRepository = diseaseRepository;
        this.vaccinationRepository = vaccinationRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (animalRepository.count() == 0) {
            seedAnimals();
        }
    }

    private Animal save(String name, String sci, String cat, String breed, String img,
                        String habitat, String region, String lifespan, String food, String water,
                        String exercise, String grooming, String shelter, double cost,
                        double tMin, double tMax, double hMin, double hMax,
                        double rMin, double rMax, double aMin, double aMax) {
        Animal a = new Animal();
        a.setName(name); a.setScientificName(sci); a.setCategory(cat); a.setBreed(breed);
        a.setImageUrl(img); a.setHabitat(habitat); a.setNativeRegion(region); a.setLifespan(lifespan);
        a.setFood(food); a.setWaterRequirement(water); a.setExerciseLevel(exercise);
        a.setGroomingLevel(grooming); a.setShelterRequirement(shelter); a.setMaintenanceCost(cost);
        a.setTempMin(tMin); a.setTempMax(tMax); a.setHumidityMin(hMin); a.setHumidityMax(hMax);
        a.setRainfallMin(rMin); a.setRainfallMax(rMax); a.setAltitudeMin(aMin); a.setAltitudeMax(aMax);
        return animalRepository.save(a);
    }

    private void d(Long id, String name, String desc, String symptoms, String prevention, String treatment) {
        diseaseRepository.save(new Disease(id, name, desc, symptoms, prevention, treatment));
    }

    private void v(Long id, String name, int weeks, String desc, String imp) {
        vaccinationRepository.save(new Vaccination(id, name, weeks, desc, imp));
    }

    private void seedAnimals() {

        // ── PETS ──────────────────────────────────────────────────────────────────

        // 1. Siberian Husky
        Animal a = save("Siberian Husky","Canis lupus familiaris","Pet","Husky",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/8/8b/Husky_L.jpg/800px-Husky_L.jpg",
                "Cold tundra & open woodlands","Siberia, Russia","12–15 years",
                "High-protein kibble, raw meat (beef/chicken)","High — ice-cold water in summers",
                "High","High","Air-conditioned indoor room in hot climates; insulated kennel in winter",
                150,-25,20,30,65,200,800,0,2500);
        d(a.getId(),"Heatstroke","Dangerous body temp elevation","Panting, drooling, red gums","Keep in AC; limit outdoor activity","Wet towels, cool area, vet");
        d(a.getId(),"Zinc-Responsive Dermatosis","Skin disorder from zinc deficiency","Crusting around eyes, muzzle","Zinc-rich diet","Zinc sulphate supplementation");
        v(a.getId(),"DHPP",6,"Core puppy vaccine","Core"); v(a.getId(),"Rabies",12,"Lethal virus prevention","Core");

        // 2. Golden Retriever
        a = save("Golden Retriever","Canis lupus familiaris","Pet","Retriever",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/9/93/Golden_Retriever_Carlos_%2810581910556%29.jpg/800px-Golden_Retriever_Carlos_%2810581910556%29.jpg",
                "Temperate grassy plains & homes","Scotland, UK","10–12 years",
                "Balanced kibble, boiled chicken, oatmeal","Medium — fresh water always available",
                "High","Medium","Indoor dog; fan/shade in summer",100,-5,28,40,75,400,1500,0,1800);
        d(a.getId(),"Hip Dysplasia","Hip joint malformation","Limping, stiffness","Healthy weight, low-impact exercise","Joint supplements, surgery");
        d(a.getId(),"Hot Spots","Moist skin infection","Red, itchy inflamed patches","Regular brushing, dry after swimming","Antiseptic washes, antibiotics");
        v(a.getId(),"DHPP",6,"Core puppy vaccine","Core"); v(a.getId(),"Rabies",12,"Rabies prevention","Core");

        // 3. Persian Cat
        a = save("Persian Cat","Felis catus","Pet","Persian",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/1/15/White_Persian_Cat.jpg/800px-White_Persian_Cat.jpg",
                "Indoor apartments","Iran (Persia)","12–17 years",
                "High-quality wet food, hairball-control dry food","Medium — prefers running fountain",
                "Low","High","Strictly indoor; A/C required for brachycephalic breathing",110,15,26,40,65,200,1200,0,2000);
        d(a.getId(),"Brachycephalic Airway Syndrome","Flat-face breathing issues","Snorting, wheezing, fatigue","Cool environments, weight control","Oxygen therapy, surgery");
        v(a.getId(),"FVRCP",8,"Feline respiratory & distemper","Core"); v(a.getId(),"Rabies",12,"Rabies prevention","Core");

        // 4. Angora Rabbit
        a = save("Angora Rabbit","Oryctolagus cuniculus","Pet","Angora",
                "https://upload.wikimedia.org/wikipedia/commons/8/88/Fluffy_white_bunny_rabbit.jpg",
                "Indoor hutches & quiet rooms","Ankara, Turkey","7–10 years",
                "Timothy hay (80%), leafy greens, pellets","Medium — continuous water bowl",
                "Medium","High","Large indoor playpen; must stay under 25°C",70,8,22,40,65,200,1000,0,1500);
        d(a.getId(),"GI Stasis (Wool Block)","Intestinal blockage from swallowed wool","Loss of appetite, no droppings","Regular brushing, high-fiber hay","Hydration, gut motility drugs");
        v(a.getId(),"RHDV2",10,"Hemorrhagic disease prevention","Core");

        // 5. Indian Pariah Dog (Indie Dog)
        a = save("Indian Pariah Dog","Canis lupus familiaris","Pet","Indie",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/5/52/Indian_Pariah_Dog_at_Kolkata.jpg/800px-Indian_Pariah_Dog_at_Kolkata.jpg",
                "Urban streets, villages, open fields","Indian Subcontinent","13–16 years",
                "Commercial dry food, boiled rice with chicken/fish","Low — adapts well to local water",
                "Medium","Low","Outdoor kennel with shade; adapts to Indian climate naturally",30,8,42,30,90,400,2000,0,2000);
        d(a.getId(),"Tick Fever (Ehrlichiosis)","Tick-borne bacterial infection","Fever, lethargy, bleeding","Monthly tick prevention","Doxycycline antibiotics");
        v(a.getId(),"DHPP",8,"Core dog vaccination","Core"); v(a.getId(),"Anti-Rabies",12,"Mandatory in India","Core");

        // 6. Labrador Retriever
        a = save("Labrador Retriever","Canis lupus familiaris","Pet","Labrador",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/3/34/Labrador_on_Quantock_%282175262184%29.jpg/800px-Labrador_on_Quantock_%282175262184%29.jpg",
                "Coastal shores & indoor homes","Newfoundland, Canada","10–12 years",
                "High-quality kibble, fish, eggs","Medium","High","Medium",
                "Indoor with outdoor access; tolerates moderate heat with shade",80,-10,32,40,80,400,1800,0,1500);
        d(a.getId(),"Obesity","Metabolic weight gain","Lethargy, joint pain","Controlled portions, exercise","Diet adjustment, vet guidance");
        v(a.getId(),"DHPP",6,"Core puppy vaccine","Core"); v(a.getId(),"Leptospirosis",12,"Bacterial disease prevention","Core");

        // 7. Beagle
        a = save("Beagle","Canis lupus familiaris","Pet","Beagle",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/1/11/Beagle_strut.jpg/800px-Beagle_strut.jpg",
                "Countryside & suburban homes","England, UK","10–15 years",
                "Balanced kibble, cooked vegetables","Medium","High","Low",
                "Indoor with fenced yard; good ventilation in hot months",60,-5,30,40,75,350,1500,0,1500);
        d(a.getId(),"Epilepsy","Recurring seizure disorder","Convulsions, loss of consciousness","Regular vet check-ups","Anti-epileptic medication");
        v(a.getId(),"DHPP",6,"Core puppy vaccine","Core"); v(a.getId(),"Bordetella",12,"Kennel cough prevention","Recommended");

        // 8. German Shepherd
        a = save("German Shepherd","Canis lupus familiaris","Pet","GSD",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/d/d0/German_Shepherd_-_Cleo.jpg/800px-German_Shepherd_-_Cleo.jpg",
                "Temperate forests & urban areas","Germany","9–13 years",
                "High-protein kibble, raw diet (BARF)","Medium — always available",
                "High","Medium","Spacious indoor/outdoor access; shading in hot weather",120,-10,30,35,75,400,1600,0,2500);
        d(a.getId(),"Degenerative Myelopathy","Progressive spinal cord disease","Hind limb weakness","Genetic screening","Physical therapy, supportive care");
        v(a.getId(),"DHPP",6,"Core vaccination","Core"); v(a.getId(),"Rabies",12,"Legally required in most states","Core");

        // 9. Indian Street Cat (Domestic Shorthair)
        a = save("Domestic Shorthair Cat","Felis catus","Pet","Shorthair",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/b/b3/Domestic_Cat_Shorthair.jpg/800px-Domestic_Cat_Shorthair.jpg",
                "Indoor homes & semi-urban environments","Worldwide","12–16 years",
                "Commercial wet/dry cat food, cooked fish","Low — self-regulating",
                "Low","Low","Indoor or semi-outdoor; tolerates Indian heat with shade",25,10,38,30,80,200,2000,0,2000);
        d(a.getId(),"Feline Upper Respiratory Infection","Cat flu virus","Sneezing, discharge, fever","Vaccination, avoid overcrowding","Antibiotics, supportive care");
        v(a.getId(),"FVRCP",8,"Core feline vaccine","Core");

        // ── LIVESTOCK ────────────────────────────────────────────────────────────

        // 10. Camel (Dromedary)
        a = save("Camel (Dromedary)","Camelus dromedarius","Livestock","Arabian",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/4/43/07._Camel_Profile%2C_near_Silverton%2C_NSW%2C_07.07.2007.jpg/800px-07._Camel_Profile%2C_near_Silverton%2C_NSW%2C_07.07.2007.jpg",
                "Hot arid deserts & scrublands","Middle East / North Africa","40–50 years",
                "Dry grasses, thorny plants, hay, grains","Very Low — stores in hump",
                "Medium","Low","Open paddock with shade roof; wind protection",80,15,50,10,45,50,450,0,1200);
        d(a.getId(),"Trypanosomiasis (Surra)","Parasitic blood disease","Fever, anemia, weight loss","Fly control","Antiprotozoal drugs");
        v(a.getId(),"Camel Pox Vaccine",24,"Immunization against Camel Pox","Recommended");

        // 11. Alpaca
        a = save("Alpaca","Vicugna pacos","Livestock","Huacaya",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/0/0e/Alpaca_in_Higashiyama_Zoo_-_1.jpg/800px-Alpaca_in_Higashiyama_Zoo_-_1.jpg",
                "High-altitude alpine pastures","Andes Mountains, South America","15–20 years",
                "Orchard grass hay, pasture forage, alpaca pellets","Medium — cool water supply",
                "Medium","Medium","Three-sided field shelter; fan-cooling in humid areas",90,-15,22,20,60,300,1000,1000,4500);
        d(a.getId(),"Meningeal Worm","Neurological parasite","Head tilt, stiffness, paralysis","Regular deworming","High-dose dewormers");
        v(a.getId(),"CDT Vaccine",8,"Enterotoxemia & tetanus prevention","Core");

        // 12. Murrah Buffalo
        a = save("Murrah Buffalo","Bubalus bubalis","Livestock","Murrah",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/8/8e/Murrah_buffalo.JPG/800px-Murrah_buffalo.JPG",
                "Wetlands, river valleys, farms","Haryana & Punjab, India","20–25 years",
                "Green fodder (maize, bajra, sugarcane tops), silage, wheat straw","High — loves wallowing in water",
                "Low","Low","Shaded shed with water pool or mud wallow area for cooling",60,10,40,50,90,800,2500,0,600);
        d(a.getId(),"Foot-and-Mouth Disease","Viral blister disease","Sores in mouth and feet","Vaccination every 6 months","Antiviral treatment, isolation");
        d(a.getId(),"Mastitis","Udder infection from bacteria","Swollen, hot udder, reduced milk","Hygiene during milking","Antibiotics, teat dipping");
        v(a.getId(),"FMD Vaccine",0,"Mandatory in India every 6 months","Core"); v(a.getId(),"HS Vaccine",0,"Hemorrhagic septicemia prevention","Core");

        // 13. Sahiwal Cow
        a = save("Sahiwal Cow","Bos indicus","Livestock","Sahiwal",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/3/31/Sahiwala_02_%28cropped%29.JPG/800px-Sahiwala_02_%28cropped%29.JPG",
                "Dry tropical and semi-arid plains","Punjab & Sindh (India/Pakistan)","18–22 years",
                "Green fodder, dry hay, oilcakes, mineral licks","Medium — tolerates water scarcity better than European breeds",
                "Low","Low","Open shed with ventilation fan; tolerates tropical heat",40,8,45,30,80,300,1800,0,900);
        d(a.getId(),"Brucellosis","Bacterial reproductive disease","Abortion, infertility","Brucella vaccine for heifers","Antibiotics; test & cull policy");
        v(a.getId(),"FMD Vaccine",0,"Mandatory","Core"); v(a.getId(),"Brucella Vaccine",5,"Prevents reproductive failure","Core");

        // 14. Kodi Kozhi (Aseel Chicken)
        a = save("Aseel Chicken","Gallus gallus domesticus","Poultry","Aseel",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/2/2c/%28Vaal_Seval%29_from_Alanganallur%2C_Madurai_%28cropped%29.jpg/800px-%28Vaal_Seval%29_from_Alanganallur%2C_Madurai_%28cropped%29.jpg",
                "Dry tropical areas, rural farms","South India / Sri Lanka","5–7 years",
                "Maize, sorghum, kitchen scraps, insects","Low — standard poultry water",
                "Medium","Low","Open coop with shade; tolerates hot dry climates",15,12,44,30,80,400,2000,0,800);
        d(a.getId(),"Newcastle Disease","Viral respiratory & nervous disease","Gasping, diarrhea, twisted neck","Vaccination, biosecurity","Supportive care; no cure");
        v(a.getId(),"Newcastle Disease Vaccine",0,"Annual vaccination","Core"); v(a.getId(),"Marek's Disease Vaccine",1,"Day-1 vaccination at hatchery","Core");

        // 15. Nile Tilapia (Fish Farming)
        a = save("Nile Tilapia","Oreochromis niloticus","Aquaculture","Nile Tilapia",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/3/3f/Til%C3%A1pia_ou_Sarotherodon_niloticus_2.jpg/800px-Til%C3%A1pia_ou_Sarotherodon_niloticus_2.jpg",
                "Warm freshwater ponds, rivers, lakes","East Africa / Nile River","6–10 years",
                "Floating pellets, algae, duckweed, agricultural by-products","Water is habitat — requires clean oxygenated water",
                "Low","Low","Pond or tank farming; optimal water temp 25–32°C",25,20,35,60,90,500,3000,0,500);
        d(a.getId(),"Aeromonas Infection","Bacterial hemorrhagic septicemia","Skin ulcers, red fins, bloating","Good water quality, low stocking density","Antibiotics in feed (oxytetracycline)");

        // 16. Boer Goat
        a = save("Boer Goat","Capra aegagrus hircus","Livestock","Boer",
                "https://upload.wikimedia.org/wikipedia/commons/9/90/Boerbok.jpg",
                "Arid & semi-arid scrublands","South Africa","8–12 years",
                "Dry brush, shrubs, hay, pellet supplement","Low — efficient water user",
                "Medium","Low","Open paddock with basic shelter; heat tolerant",35,5,40,20,70,200,800,0,1800);
        d(a.getId(),"Caprine Arthritis Encephalitis (CAE)","Viral joint/brain disease","Swollen knees, weight loss","Test & cull infected animals","No cure; anti-inflammatory support");
        v(a.getId(),"CCPP Vaccine",0,"Contagious caprine pleuropneumonia","Recommended"); v(a.getId(),"PPR Vaccine",0,"Goat plague prevention","Core");

        // 17. Domestic Pig (Large White)
        a = save("Large White Pig","Sus scrofa domesticus","Livestock","Large White",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/2/26/Large_white_pig_in_wallow.jpg/800px-Large_white_pig_in_wallow.jpg",
                "Temperate farmlands & pig pens","Yorkshire, England","10–15 years",
                "Commercial pig grower feed, kitchen waste (cooked), root vegetables","High — wallowing in water/mud required for cooling",
                "Medium","Low","Enclosed pen with mud wallow or sprinkler; cannot sweat, very heat-sensitive",70,5,28,40,80,400,2000,0,1000);
        d(a.getId(),"African Swine Fever","Fatal hemorrhagic viral disease","High fever, internal bleeding, death","Strict biosecurity; no vaccine available","No treatment; cull infected herds");
        v(a.getId(),"Classical Swine Fever Vaccine",4,"Mandatory vaccination","Core"); v(a.getId(),"FMD Vaccine",0,"Mandatory","Core");

        // ── EXOTIC / WILDLIFE ──────────────────────────────────────────────────

        // 18. Green Iguana
        a = save("Green Iguana","Iguana iguana","Exotic","Iguana",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/2/21/Iguana_iguana_%28male_resting%29.jpg/800px-Iguana_iguana_%28male_resting%29.jpg",
                "Tropical rainforest canopies","Central & South America","10–20 years",
                "Dark leafy greens, squash, mango, papaya, hibiscus flowers","Low — needs daily misting",
                "Low","Low","Large humid terrarium; UVB lighting mandatory; temp 28–35°C",80,24,40,60,90,1500,4000,0,1000);
        d(a.getId(),"Metabolic Bone Disease","UVB & calcium deficiency","Soft jaw, limb deformities, paralysis","Proper UVB lighting and calcium dusting","Calcium supplementation, vet care");

        // 19. Sulcata Tortoise
        a = save("Sulcata Tortoise","Centrochelys sulcata","Exotic","African Spurred",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/2/27/Sulcata_Tortoise_%285%29_%288679964197%29.jpg/800px-Sulcata_Tortoise_%285%29_%288679964197%29.jpg",
                "Semi-arid Sahel grasslands","Sub-Saharan Africa","70–100 years",
                "Dry grasses, hay, cactus pads, leafy greens","Very Low — absorbs water from food",
                "Low","Low","Large outdoor enclosure; dry warm climate essential; hibernal shelter in cool nights",60,15,45,10,55,50,400,0,600);
        d(a.getId(),"Respiratory Infection","Bacterial/viral airway infection","Wheezing, mucus discharge","Warm dry housing","Antibiotics, vet care");

        // 20. Bengal Cat
        a = save("Bengal Cat","Felis catus × Prionailurus bengalensis","Exotic","Bengal",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/b/ba/Paintedcats_Red_Star_standing.jpg/800px-Paintedcats_Red_Star_standing.jpg",
                "Humid tropical forests & urban homes","India / Asia","12–16 years",
                "High-protein wet food, raw chicken/rabbit","Medium — prefers running water",
                "High","Low","Indoor with climbing structures; tolerates warm humid weather well",120,10,34,40,80,600,2500,0,1500);
        d(a.getId(),"Hypertrophic Cardiomyopathy (HCM)","Heart muscle thickening","Difficulty breathing, lethargy","Annual cardiac screening","Beta blockers, diuretics");
        v(a.getId(),"FVRCP",8,"Core feline vaccine","Core");

        // 21. Scarlet Macaw
        a = save("Scarlet Macaw","Ara macao","Exotic","Macaw",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/4/47/Scarlet_macaw_%28Ara_macao_cyanopterus%29_Copan.jpg/800px-Scarlet_macaw_%28Ara_macao_cyanopterus%29_Copan.jpg",
                "Humid tropical rainforests","Central & South America","40–50 years",
                "Fruits, nuts, seeds, berries, leafy greens","Medium — fresh water daily",
                "High","Medium","Large cage or indoor aviary; requires high humidity and warmth",200,18,35,55,85,1500,4000,0,1000);
        d(a.getId(),"Psittacosis (Parrot Fever)","Bacterial infection from Chlamydia psittaci","Nasal discharge, lethargy, diarrhea","Regular vet checks, hygiene","Doxycycline antibiotic");

        // 22. Koi Fish
        a = save("Koi Fish","Cyprinus rubrofuscus","Aquaculture","Japanese Koi",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/1/10/Ojiya_Nishikigoi_no_Sato_ac_%283%29.jpg/800px-Ojiya_Nishikigoi_no_Sato_ac_%283%29.jpg",
                "Freshwater ponds & garden lakes","China / Japan","20–35 years",
                "Koi pellets, wheat germ, duckweed, watermelon","Water is habitat — needs clean filtered water",
                "Low","Low","Outdoor pond min. 1000L; temp 15–28°C; good filtration essential",150,5,28,50,80,400,2000,0,500);
        d(a.getId(),"Koi Herpesvirus (KHV)","Lethal viral gill disease","Gill necrosis, gasping at surface","Quarantine new fish","No treatment; prevention via isolation");

        // ── FARM ANIMALS ─────────────────────────────────────────────────────

        // 23. Indian Runner Duck
        a = save("Indian Runner Duck","Anas platyrhynchos domesticus","Poultry","Runner Duck",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/0/09/Runner-ducks.jpg/800px-Runner-ducks.jpg",
                "Rice paddies, ponds, wetlands","South / Southeast Asia","8–12 years",
                "Aquatic insects, snails, commercial duck pellets, grain","Very High — needs pond or large water tub daily",
                "Medium","Low","Open farm with water access; excellent in warm humid tropical areas",20,10,40,55,90,800,3000,0,700);
        d(a.getId(),"Duck Plague (Duck Viral Enteritis)","Herpes virus — fatal to ducks","Bloody discharge, sudden death","Annual vaccination","Supportive care; no effective treatment");
        v(a.getId(),"Duck Plague Vaccine",0,"Annual vaccination","Core");

        // 24. Emu
        a = save("Emu","Dromaius novaehollandiae","Exotic","Emu",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9d/Emu_1_-_Tidbinbilla.jpg/800px-Emu_1_-_Tidbinbilla.jpg",
                "Open dry grasslands & scrublands","Australia","10–20 years",
                "Native seeds, grass, berries, insects, fruits","Medium — drinks large amounts when available",
                "High","Low","Large open fenced paddock; very heat resistant; poor in wet cold climates",50,5,45,15,60,200,700,0,1000);
        d(a.getId(),"Internal Parasites","Worm infestation","Weight loss, diarrhoea","Routine deworming","Anthelmintic drugs");

        // 25. Honey Bee Colony
        a = save("Honey Bee","Apis mellifera","Insect Farming","Italian Bee",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/4/4d/Apis_mellifera_Western_honey_bee.jpg/800px-Apis_mellifera_Western_honey_bee.jpg",
                "Flower-rich meadows, forests, farmland","Worldwide","Colony lifespan indefinite","Nectar and pollen from flowers","Needs clean water source within 500m",
                "High","Low","Wooden Langstroth hive in partial shade; temp 10–35°C optimal",30,5,35,40,80,400,2000,0,3000);
        d(a.getId(),"Varroa Mite Infestation","Ectoparasitic mite sucking bee blood","Deformed wings, colony collapse","Acaricide treatment in autumn","Oxalic acid, formic acid treatments");

        // 26. Freshwater Prawn (Scampi)
        a = save("Giant Freshwater Prawn","Macrobrachium rosenbergii","Aquaculture","Freshwater Prawn",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/a/a4/Macrobrachium_rosenbergii.jpg/800px-Macrobrachium_rosenbergii.jpg",
                "Warm tropical freshwater rivers and ponds","Southeast Asia","1–2 years",
                "Pelleted feed, algae, organic detritus, small invertebrates","Water is habitat — warm, freshwater above 25°C",
                "Low","Low","Earthen pond or tank; needs water temp 27–31°C; slightly saline during larval stage",30,24,36,65,95,1000,3500,0,300);
        d(a.getId(),"White Spot Syndrome","Viral disease causing white spots on shell","White spots, lethargy, mass mortality","Water quality control, biosecurity","No treatment; pond drainage and disinfection");

        // 27. Silkworm
        a = save("Silkworm","Bombyx mori","Insect Farming","Mulberry Silkworm",
                "https://upload.wikimedia.org/wikipedia/commons/4/47/Pairedmoths.jpg",
                "Mulberry orchards, sericulture farms","China / India","45-day lifecycle",
                "Fresh mulberry leaves only","Moisture from leaves — avoid waterlogged conditions",
                "Low","Low","Indoor rearing trays; optimal temp 23–28°C; humidity 65–80%",10,20,30,60,80,700,2500,0,1500);
        d(a.getId(),"Grasserie (Silkworm Viral Disease)","Nuclear polyhedrosis virus","Swollen, glossy body, liquefaction","Disinfect rearing equipment","Destroy infected batches; formaldehyde disinfection");

        // 28. Indian Peafowl (Peacock)
        a = save("Indian Peafowl","Pavo cristatus","Exotic","Peacock",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/7/7f/Peacock_on_tree_%2852077240794%29.jpg/800px-Peacock_on_tree_%2852077240794%29.jpg",
                "Tropical forests and farmland","Indian Subcontinent","15–20 years",
                "Grains, berries, insects, small reptiles, seeds","Medium — fresh water daily",
                "Medium","Low","Large open enclosure with roosting trees; thrives in Indian tropical climate",40,10,42,40,90,600,2500,0,1500);
        d(a.getId(),"Coccidiosis","Intestinal parasitic disease","Diarrhoea, weight loss","Dry clean housing, anticoccidial drugs in feed","Amprolium or sulphonamide treatment");
        v(a.getId(),"Newcastle Disease Vaccine",0,"Annual prevention","Core");

        // 29. Rabbit (New Zealand White)
        a = save("New Zealand White Rabbit","Oryctolagus cuniculus","Pet","New Zealand White",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/0/0a/Kaninchen1.jpg/800px-Kaninchen1.jpg",
                "Temperate grasslands and indoor farms","New Zealand","5–8 years",
                "Timothy hay, pellets, fresh leafy greens, carrots","Medium — constant water supply",
                "Medium","Medium","Indoor hutch or outdoor pen below 28°C; not heat-tolerant",45,5,25,40,70,300,1000,0,1200);
        d(a.getId(),"Snuffles (Pasteurellosis)","Bacterial respiratory infection","Runny nose, sneezing, conjunctivitis","Good ventilation, reduce stress","Antibiotics — penicillin/enrofloxacin");
        v(a.getId(),"RHDV2",10,"Hemorrhagic disease prevention","Core");

        // 30. Himalayan Sheep (Gaddi)
        a = save("Himalayan Sheep (Gaddi)","Ovis aries","Livestock","Gaddi",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/2/2c/Flock_of_sheep.jpg/800px-Flock_of_sheep.jpg",
                "High-altitude alpine meadows","Himachal Pradesh / Uttarakhand, India","10–12 years",
                "Alpine grasses, shrubs, hay","Low — grazes in highland snowmelt areas",
                "High","Low","Open highland pasture; thrives in cold; does not survive humid tropical zones",25,-20,20,30,70,400,1500,500,5000);
        d(a.getId(),"Foot Rot (Interdigital Necrobacillosis)","Bacterial hoof disease","Lameness, foul-smelling hoof","Hoof trimming, dry pen floors","Foot bath with zinc sulphate, antibiotics");
        v(a.getId(),"PPR Vaccine",0,"Plague des Petits Ruminants prevention","Core"); v(a.getId(),"FMD Vaccine",0,"Mandatory","Core");

        // 31. Brahman Cattle (Zebu)
        a = save("Brahman Cattle","Bos indicus","Livestock","Brahman",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/5/52/Brahman_cow.jpg/800px-Brahman_cow.jpg",
                "Hot humid tropics and semi-arid areas","South Asia / USA","15–20 years",
                "Hay, silage, tropical grasses, sugarcane tops","Medium","Low","Low",
                "Open paddock with shade; highly heat-tolerant; adapts to tropical India easily",55,5,45,30,90,300,2200,0,700);
        d(a.getId(),"Bovine Respiratory Disease Complex","Viral-bacterial pneumonia","Coughing, nasal discharge, fever","Vaccination, reduce stress","Antibiotics — florfenicol, tulathromycin");
        v(a.getId(),"FMD Vaccine",0,"Mandatory in India","Core"); v(a.getId(),"HS Vaccine",0,"Hemorrhagic Septicaemia prevention","Core");

        // 32. Japanese Quail
        a = save("Japanese Quail","Coturnix japonica","Poultry","Japanese Quail",
                "https://upload.wikimedia.org/wikipedia/commons/thumb/d/db/Japanese_Quail.jpg/800px-Japanese_Quail.jpg",
                "Temperate grasslands and farmland","East Asia","2–5 years",
                "Commercial quail feed, grain, greens, insects","Low","Medium","Low",
                "Indoor cage or covered pen; tolerates a wide range of climates",15,5,38,35,80,300,1800,0,1500);
        d(a.getId(),"Ulcerative Enteritis (Quail Disease)","Bacterial intestinal disease","Bloody droppings, sudden death","Biosecurity, clean water","Bacitracin or streptomycin in water");
        v(a.getId(),"Newcastle Disease Vaccine",0,"Annual prevention","Core");

        // --- NEW 68 ANIMALS TO REACH 100 ---
        // PETS (Dogs)
        a = save("Poodle","Canis lupus familiaris","Pet","Poodle","https://upload.wikimedia.org/wikipedia/commons/thumb/f/f8/Full_attention_%288067543690%29.jpg/800px-Full_attention_%288067543690%29.jpg",
                "Indoor homes","Europe","12–15 years","Kibble, cooked meat","Low","High","Medium","Indoor with daily walks",60,5,30,40,70,300,1500,0,2000);
        a = save("Rottweiler","Canis lupus familiaris","Pet","Rottweiler","https://upload.wikimedia.org/wikipedia/commons/thumb/2/26/Rottweiler_standing_facing_left.jpg/800px-Rottweiler_standing_facing_left.jpg",
                "Farms, homes","Germany","8–10 years","High-protein dog food","Medium","High","Low","Needs large yard, heat sensitive",100,-5,26,40,75,400,1600,0,1500);
        a = save("Pug","Canis lupus familiaris","Pet","Pug","https://upload.wikimedia.org/wikipedia/commons/thumb/f/f3/Mops-duke-mopszucht-vom-maegdebrunnen.jpg/800px-Mops-duke-mopszucht-vom-maegdebrunnen.jpg",
                "Indoor homes","China","12–15 years","Commercial dog food","Low","Low","High","Strictly indoor, very heat sensitive",20,10,25,30,60,200,1000,0,1200);
        a = save("Shih Tzu","Canis lupus familiaris","Pet","Shih Tzu","https://upload.wikimedia.org/wikipedia/commons/d/df/Shihtzu_%28cropped%29.jpg",
                "Indoor homes","Tibet","10–16 years","Premium kibble","Low","Low","High","Strictly indoor, sensitive to heat",15,10,26,35,65,200,1200,0,1500);
        a = save("Bulldog","Canis lupus familiaris","Pet","Bulldog","https://upload.wikimedia.org/wikipedia/commons/a/a3/Whitebulldog.jpg",
                "Indoor homes","England","8–10 years","Premium dog food","Low","Low","High","Indoor with A/C, extremely heat sensitive",25,12,24,30,60,200,1000,0,1000);
        a = save("Dobermann","Canis lupus familiaris","Pet","Dobermann","https://upload.wikimedia.org/wikipedia/commons/thumb/a/ac/Dobermann_handling.jpg/800px-Dobermann_handling.jpg",
                "Suburban homes","Germany","10–13 years","High-protein kibble","Medium","High","Medium","Needs exercise, sensitive to extreme cold",80,10,32,40,75,400,1500,0,1500);
        a = save("Dachshund","Canis lupus familiaris","Pet","Dachshund","https://upload.wikimedia.org/wikipedia/commons/thumb/b/be/%EB%8B%A5%EC%8A%A4%ED%9B%88%ED%8A%B8%28%EB%8B%A8%EB%AA%A8%EC%A2%85%29_%28Dachshund_%28Short%29%29.jpg/800px-%EB%8B%A5%EC%8A%A4%ED%9B%88%ED%8A%B8%28%EB%8B%A8%EB%AA%A8%EC%A2%85%29_%28Dachshund_%28Short%29%29.jpg",
                "Indoor homes","Germany","12–16 years","Small breed kibble","Low","Medium","Low","Indoor, avoid stairs",15,5,30,40,75,300,1500,0,1500);
        a = save("Great Dane","Canis lupus familiaris","Pet","Great Dane","https://upload.wikimedia.org/wikipedia/commons/thumb/e/e0/Dog_niemiecki_%C5%BC%C3%B3%C5%82ty_LM980.jpg/800px-Dog_niemiecki_%C5%BC%C3%B3%C5%82ty_LM980.jpg",
                "Large homes","Germany","8–10 years","Large breed kibble","Medium","Low","Low","Spacious indoor, moderate exercise",150,5,28,40,70,400,1500,0,1500);
        a = save("Chihuahua","Canis lupus familiaris","Pet","Chihuahua","https://upload.wikimedia.org/wikipedia/commons/thumb/3/34/Chihuahua_1.jpg/800px-Chihuahua_1.jpg",
                "Indoor homes","Mexico","12–20 years","Small kibble","Low","Low","Medium","Strictly indoor, needs sweater in winter",5,15,35,30,70,100,1000,0,2000);

        // PETS (Cats)
        a = save("Maine Coon","Felis catus","Pet","Maine Coon","https://upload.wikimedia.org/wikipedia/commons/8/87/M%C3%A2le_Black_Silver_Blotched_Tabby.jpeg",
                "Homes","USA","12–15 years","High protein cat food","Medium","Medium","Medium","Indoor/outdoor, tolerates cold well",40,-5,25,40,80,400,1800,0,2000);
        a = save("Ragdoll","Felis catus","Pet","Ragdoll","https://upload.wikimedia.org/wikipedia/commons/6/64/Ragdoll_from_Gatil_Ragbelas.jpg",
                "Indoor homes","USA","12–15 years","Premium wet food","Low","Low","Medium","Strictly indoor",30,10,28,40,70,200,1200,0,1500);
        a = save("Sphynx","Felis catus","Pet","Sphynx","https://upload.wikimedia.org/wikipedia/commons/thumb/8/89/Sphynx_-_cat._img_031.jpg/800px-Sphynx_-_cat._img_031.jpg",
                "Indoor homes","Canada","10–14 years","High calorie cat food","Low","Low","Low","Strictly indoor, needs warmth, sensitive to sun",25,20,32,30,60,100,800,0,1000);
        a = save("Scottish Fold","Felis catus","Pet","Scottish Fold","https://upload.wikimedia.org/wikipedia/commons/b/ba/Scottish_Fold_-_CFF_cat_show_Heinola_2008-05-03_IMG_7882.JPG",
                "Indoor homes","Scotland","11–14 years","Cat food","Low","Low","Low","Indoor, avoid joint stress",25,10,28,40,75,200,1200,0,1500);
        a = save("British Shorthair","Felis catus","Pet","British Shorthair","https://upload.wikimedia.org/wikipedia/commons/thumb/2/2d/Mystica_from_British_Empire_Cattery.jpg/800px-Mystica_from_British_Empire_Cattery.jpg",
                "Indoor homes","UK","12–17 years","Premium cat food","Low","Low","Low","Indoor, tolerates cold better than heat",25,5,26,40,80,300,1500,0,1500);
        a = save("Abyssinian","Felis catus","Pet","Abyssinian","https://upload.wikimedia.org/wikipedia/commons/thumb/9/9b/Gustav_chocolate.jpg/800px-Gustav_chocolate.jpg",
                "Homes","Egypt","12–15 years","High protein cat food","Medium","High","Low","Indoor with high activity, loves climbing",20,15,32,40,70,200,1200,0,2000);

        // SMALL PETS
        a = save("Guinea Pig","Cavia porcellus","Pet","Guinea Pig","https://upload.wikimedia.org/wikipedia/commons/thumb/3/30/George_the_amazing_guinea_pig.jpg/800px-George_the_amazing_guinea_pig.jpg",
                "Indoor cages","Andes","4–8 years","Timothy hay, vitamin C rich veggies","Medium","Low","High","Large cage, heat sensitive (max 25C)",10,15,25,40,70,100,1000,0,2500);
        a = save("Golden Hamster","Mesocricetus auratus","Pet","Hamster","https://upload.wikimedia.org/wikipedia/commons/thumb/6/6b/Golden_hamster_front_1.jpg/800px-Golden_hamster_front_1.jpg",
                "Indoor cages","Syria","2–3 years","Hamster mix, fresh veggies","Low","Low","High","Solitary, requires exercise wheel",5,18,26,40,60,100,800,0,1500);
        a = save("Ferret","Mustela putorius furo","Pet","Ferret","https://upload.wikimedia.org/wikipedia/commons/thumb/3/32/Ferret_2008.png/800px-Ferret_2008.png",
                "Indoor cages","Europe","5–10 years","High protein meat diet","Medium","High","Medium","Needs playtime, highly heat sensitive",10,10,24,40,65,200,1000,0,1500);
        a = save("Chinchilla","Chinchilla lanigera","Pet","Chinchilla","https://upload.wikimedia.org/wikipedia/commons/thumb/1/18/Chinchilla_lanigera_%28Wroclaw_zoo%29-2.JPG/800px-Chinchilla_lanigera_%28Wroclaw_zoo%29-2.JPG",
                "Indoor cages","Andes","10–20 years","Chinchilla pellets, hay","Low","Medium","Low","Strictly indoor, requires dust baths, highly heat sensitive",10,10,22,20,50,50,500,1000,4000);
        a = save("Hedgehog","Atelerix albiventris","Pet","Hedgehog","https://upload.wikimedia.org/wikipedia/commons/thumb/e/e1/African_Pygmy_Hedgehog.jpg/800px-African_Pygmy_Hedgehog.jpg",
                "Indoor cages","Africa","3–8 years","High protein insectivore diet","Low","Low","Low","Solitary, needs warmth (23-26C)",5,23,28,30,60,100,800,0,1000);

        // BIRDS (Pet)
        a = save("Cockatiel","Nymphicus hollandicus","Pet","Cockatiel","https://upload.wikimedia.org/wikipedia/commons/thumb/8/8a/Cockatiel_3.jpg/800px-Cockatiel_3.jpg",
                "Indoor aviaries","Australia","10–14 years","Seeds, pellets, vegetables","Low","Medium","Low","Large cage, needs social interaction",5,15,30,30,70,100,1000,0,1500);
        a = save("Budgerigar","Melopsittacus undulatus","Pet","Budgie","https://upload.wikimedia.org/wikipedia/commons/thumb/4/4a/Budgerigar-male-strzelecki-qld.jpg/800px-Budgerigar-male-strzelecki-qld.jpg",
                "Indoor cages","Australia","5–10 years","Seeds, fresh greens","Low","Low","Low","Very social, keep in pairs",2,15,32,30,60,100,800,0,1000);
        a = save("African Grey Parrot","Psittacus erithacus","Pet","African Grey","https://upload.wikimedia.org/wikipedia/commons/thumb/c/c0/Psittacus_erithacus_-perching_on_tray-8.jpg/800px-Psittacus_erithacus_-perching_on_tray-8.jpg",
                "Indoor aviaries","Africa","40–60 years","Pellets, fruits, nuts","Medium","High","Low","Highly intelligent, requires mental stimulation",20,18,30,50,80,500,2000,0,1500);
        a = save("Canary","Serinus canaria domestica","Pet","Canary","https://upload.wikimedia.org/wikipedia/commons/thumb/c/ce/GelbA.JPG/800px-GelbA.JPG",
                "Indoor cages","Macaronesia","5–10 years","Canary seed mix","Low","Low","Low","Avoid drafts, keep away from fumes",2,15,25,40,70,100,1000,0,1500);
        a = save("Zebra Finch","Taeniopygia guttata","Pet","Zebra Finch","https://upload.wikimedia.org/wikipedia/commons/thumb/c/c2/Zebra_finch_group.png/800px-Zebra_finch_group.png",
                "Indoor cages","Australia","5–9 years","Finch seed mix","Low","Low","Low","Keep in flocks, active fliers",2,15,30,30,60,100,800,0,1000);

        // LIVESTOCK (Cattle & Goats & Sheep)
        a = save("Holstein Friesian","Bos taurus","Livestock","Holstein","https://upload.wikimedia.org/wikipedia/commons/thumb/2/27/Holstein_dairy_cows.jpg/800px-Holstein_dairy_cows.jpg",
                "Dairy farms","Netherlands","4–5 years (productive)","High quality forage, grain","High","Low","Low","Needs cool climate for max milk production",600,0,25,40,80,500,2500,0,2000);
        a = save("Jersey Cattle","Bos taurus","Livestock","Jersey","https://upload.wikimedia.org/wikipedia/commons/thumb/5/55/Bou%C3%ABts_d%27J%C3%A8rri_%C3%8Agypte_5_J%C3%A8rri_Mai_2009.jpg/800px-Bou%C3%ABts_d%27J%C3%A8rri_%C3%8Agypte_5_J%C3%A8rri_Mai_2009.jpg",
                "Dairy farms","Jersey (UK)","20 years","Pasture grass, hay","High","Low","Low","Highly adaptable to heat compared to other dairy cows",400,5,35,40,85,400,2000,0,2000);
        a = save("Angus Cattle","Bos taurus","Livestock","Angus","https://upload.wikimedia.org/wikipedia/commons/thumb/8/87/Angus_cattle_on_pasture.jpg/800px-Angus_cattle_on_pasture.jpg",
                "Pastures","Scotland","10–15 years","Grass, hay","Medium","Low","Low","Very hardy in cold weather",500,-10,30,40,80,400,2000,0,2000);
        a = save("Hereford Cattle","Bos taurus","Livestock","Hereford","https://upload.wikimedia.org/wikipedia/commons/thumb/b/ba/Hereford_cow%2C_Souris%2C_Prince_Edward_Island.jpg/800px-Hereford_cow%2C_Souris%2C_Prince_Edward_Island.jpg",
                "Pastures","England","15 years","Grass, forage","Medium","Low","Low","Excellent foragers, highly adaptable",500,-5,35,40,80,400,2000,0,2000);
        a = save("Anglo-Nubian Goat","Capra hircus","Livestock","Nubian","https://upload.wikimedia.org/wikipedia/commons/thumb/0/02/Anglo-Nubian_goat_2.jpg/800px-Anglo-Nubian_goat_2.jpg",
                "Farms","UK","10–15 years","Browse, hay, grain","Low","Low","Low","Excellent heat tolerance, vocal",60,10,40,30,75,300,1500,0,2000);
        a = save("Alpine Goat","Capra hircus","Livestock","Alpine","https://upload.wikimedia.org/wikipedia/commons/thumb/7/7a/Troupeau_ch%C3%A8vres_alpines201.jpg/800px-Troupeau_ch%C3%A8vres_alpines201.jpg",
                "Farms, mountains","Alps","10–15 years","Hay, pasture","Low","Medium","Low","Great milkers, cold hardy",60,-10,28,40,80,400,2000,0,3000);
        a = save("Saanen Goat","Capra hircus","Livestock","Saanen","https://upload.wikimedia.org/wikipedia/commons/f/f5/Saanenziege.jpg",
                "Dairy farms","Switzerland","10 years","High quality hay","Low","Low","Low","Needs shade, sensitive to strong sun",65,-5,25,40,75,400,2000,0,2500);
        a = save("Merino Sheep","Ovis aries","Livestock","Merino","https://upload.wikimedia.org/wikipedia/commons/thumb/1/1a/Merino_sheep_flock.jpg/800px-Merino_sheep_flock.jpg",
                "Arid ranges","Spain","10–12 years","Pasture, scrub","Low","Low","Low","Produces fine wool, highly adaptable to dry heat",50,5,38,20,60,200,1000,0,2500);
        a = save("Dorper Sheep","Ovis aries","Livestock","Dorper","https://upload.wikimedia.org/wikipedia/commons/thumb/f/f2/Point_Buchon_Trail_sheep.jpg/800px-Point_Buchon_Trail_sheep.jpg",
                "Arid regions","South Africa","10 years","Pasture","Low","Low","Low","Hair sheep (no shearing), very heat tolerant",60,10,42,20,60,200,800,0,2000);
        a = save("Suffolk Sheep","Ovis aries","Livestock","Suffolk","https://upload.wikimedia.org/wikipedia/commons/thumb/6/69/7_month_old_Suffolk_Ram_Lamb.JPG/800px-7_month_old_Suffolk_Ram_Lamb.JPG",
                "Farms","UK","10–12 years","Rich pasture","Medium","Low","Low","Fast growing, prefers temperate climates",80,-5,30,40,80,400,1500,0,2000);

        // EQUINES
        a = save("Donkey","Equus asinus","Livestock","Donkey","https://upload.wikimedia.org/wikipedia/commons/1/1a/Donkey_in_Clovelly%2C_North_Devon%2C_England.jpg",
                "Farms, arid lands","Africa","25–30 years","Poor quality forage, hay","Medium","Low","Low","Highly drought resistant, avoid rich grass",150,5,45,10,50,100,800,0,2500);
        a = save("Mule","Equus mulus","Livestock","Mule","https://upload.wikimedia.org/wikipedia/commons/thumb/7/71/Pack_Mules_Waiting_%2815755930793%29.jpg/800px-Pack_Mules_Waiting_%2815755930793%29.jpg",
                "Farms, mountains","Worldwide","30–40 years","Hay, pasture","Medium","High","Low","Stronger than horses, very hardy",400,0,40,20,70,200,1500,0,3000);
        a = save("Arabian Horse","Equus caballus","Livestock","Arabian","https://upload.wikimedia.org/wikipedia/commons/thumb/5/54/Halterstandingshotarabianone.jpg/800px-Halterstandingshotarabianone.jpg",
                "Deserts, farms","Arabian Peninsula","25–30 years","Quality hay, grain","High","High","Low","High endurance, heat tolerant",400,5,40,20,60,200,1200,0,2000);
        a = save("Thoroughbred","Equus caballus","Livestock","Thoroughbred","https://upload.wikimedia.org/wikipedia/commons/3/36/Applebite-Gentlemen.jpg",
                "Farms, tracks","UK","25–28 years","High energy feed, hay","High","High","Medium","Needs large space, high energy",500,-5,30,40,80,400,1500,0,2000);
        a = save("Clydesdale","Equus caballus","Livestock","Clydesdale","https://upload.wikimedia.org/wikipedia/commons/thumb/6/6e/Clydesdale_horse_by_Bonnie_Gruenberg.JPG/800px-Clydesdale_horse_by_Bonnie_Gruenberg.JPG",
                "Farms","Scotland","20–25 years","Hay, grain","Medium","Medium","Medium","Draft horse, tolerates cold well",800,-15,25,40,85,500,2000,0,1500);

        // PIGS & OTHERS
        a = save("Duroc Pig","Sus scrofa domesticus","Livestock","Duroc","https://upload.wikimedia.org/wikipedia/commons/thumb/1/1f/20231102_-_Rouxbio_-_09_%28cropped%29.jpg/800px-20231102_-_Rouxbio_-_09_%28cropped%29.jpg",
                "Farms","USA","10–15 years","Pig feed, corn","High","Low","Low","Fast growth, outdoor hardy",300,-5,30,40,80,400,1500,0,1500);
        a = save("Berkshire Pig","Sus scrofa domesticus","Livestock","Berkshire","https://upload.wikimedia.org/wikipedia/commons/thumb/9/93/Adelaide_champion_Berkshire_boar_2005.jpg/800px-Adelaide_champion_Berkshire_boar_2005.jpg",
                "Farms","UK","10 years","Pig feed, forage","Medium","Low","Low","Excellent meat quality, dark skin prevents sunburn",250,-5,32,40,80,400,1500,0,1500);
        a = save("Llama","Lama glama","Livestock","Llama","https://upload.wikimedia.org/wikipedia/commons/thumb/f/f7/Llamas%2C_Vernagt-Stausee%2C_Italy.jpg/800px-Llamas%2C_Vernagt-Stausee%2C_Italy.jpg",
                "Mountains, farms","Andes","15–25 years","Pasture, hay","Medium","Low","Low","Excellent guard animal, cold hardy",150,-15,25,30,70,300,1200,1000,4000);

        // POULTRY
        a = save("Leghorn Chicken","Gallus domesticus","Poultry","Leghorn","https://upload.wikimedia.org/wikipedia/commons/thumb/6/62/Leghorn_cockerel_and_hen.jpg/800px-Leghorn_cockerel_and_hen.jpg",
                "Farms","Italy","5–7 years","Layer feed","Low","Low","Low","Prolific egg layers, active foragers",2,5,35,40,80,400,2000,0,1500);
        a = save("Rhode Island Red","Gallus domesticus","Poultry","Rhode Island Red","https://upload.wikimedia.org/wikipedia/commons/thumb/8/83/Rhode_Island_Red_cock%2C_cropped.jpg/800px-Rhode_Island_Red_cock%2C_cropped.jpg",
                "Backyards, farms","USA","5–8 years","Poultry feed, scraps","Low","Low","Low","Dual purpose, very hardy in all climates",3,-10,32,40,80,400,2000,0,1500);
        a = save("Plymouth Rock","Gallus domesticus","Poultry","Plymouth Rock","https://upload.wikimedia.org/wikipedia/commons/thumb/7/72/Sophia_and_ZsuZsu_walking_the_property.jpg/800px-Sophia_and_ZsuZsu_walking_the_property.jpg",
                "Farms","USA","6–8 years","Poultry feed","Low","Low","Low","Docile, cold hardy",3,-10,30,40,85,400,2000,0,1500);
        a = save("Sussex Chicken","Gallus domesticus","Poultry","Sussex","https://upload.wikimedia.org/wikipedia/commons/5/54/Light_sussex_hen.jpg",
                "Farms","UK","5–8 years","Poultry feed","Low","Low","Low","Excellent foragers, cold hardy",3,-5,30,40,85,400,2000,0,1500);
        a = save("Broad Breasted White Turkey","Meleagris gallopavo","Poultry","White Turkey","https://upload.wikimedia.org/wikipedia/commons/thumb/7/74/Domestic_Turkey_Macomb_county.jpg/800px-Domestic_Turkey_Macomb_county.jpg",
                "Farms","USA","2–5 years","Turkey grower feed","Low","Low","Low","Cannot fly, needs shelter from extreme weather",15,5,30,40,80,400,1500,0,1000);
        a = save("Muscovy Duck","Cairina moschata","Poultry","Muscovy","https://upload.wikimedia.org/wikipedia/commons/thumb/d/d8/Muscovy_Duck_%28Cairina_moschata%29_male_%2829039391935%29.jpg/800px-Muscovy_Duck_%28Cairina_moschata%29_male_%2829039391935%29.jpg",
                "Ponds, farms","South America","8–12 years","Insects, greens, grains","Low","Low","Low","Doesn't quack, excellent pest control",5,5,35,50,90,600,2500,0,1000);
        a = save("American Pekin Duck","Anas platyrhynchos","Poultry","Pekin","https://upload.wikimedia.org/wikipedia/commons/thumb/c/cd/Pekin_duck_-_3_-_Lake_O_the_Pines.jpg/800px-Pekin_duck_-_3_-_Lake_O_the_Pines.jpg",
                "Farms","China","9–12 years","Duck feed","Medium","Low","Low","Fast growing, requires swimming water",4,0,32,50,90,600,2500,0,1000);
        a = save("Guinea Fowl","Numididae","Poultry","Guinea Fowl","https://upload.wikimedia.org/wikipedia/commons/thumb/6/69/Helmeted_guineafowl_%28Numida_meleagris%29_-_Kruger_National_Park%2C_South_Africa.jpg/800px-Helmeted_guineafowl_%28Numida_meleagris%29_-_Kruger_National_Park%2C_South_Africa.jpg",
                "Farms, woodlands","Africa","10–15 years","Ticks, insects, seeds","Low","Low","Low","Loud alarm callers, great pest control",2,10,40,30,70,300,1500,0,1500);
        a = save("Toulouse Goose","Anser anser","Poultry","Toulouse","https://upload.wikimedia.org/wikipedia/commons/thumb/3/30/Toulouse_Geese.jpg/800px-Toulouse_Geese.jpg",
                "Farms, ponds","France","10–20 years","Grass, grains","Medium","Low","Low","Heavy bird, needs pasture to graze",10,-5,30,50,90,600,2500,0,1000);
        a = save("Homing Pigeon","Columba livia","Poultry","Pigeon","https://upload.wikimedia.org/wikipedia/commons/thumb/5/52/Homing_pigeon_in_flight.jpg/800px-Homing_pigeon_in_flight.jpg",
                "Lofts","Worldwide","10–15 years","Pigeon seed mix","Low","Medium","Medium","Needs secure loft, excellent navigators",1,0,35,40,80,400,2000,0,2000);

        // EXOTIC & AQUACULTURE & OTHERS
        a = save("Central Bearded Dragon","Pogona vitticeps","Exotic","Bearded Dragon","https://upload.wikimedia.org/wikipedia/commons/thumb/5/56/Pogona_vitticeps.jpg/800px-Pogona_vitticeps.jpg",
                "Terrariums","Australia","10–15 years","Insects, leafy greens","Low","Low","Low","Needs basking spot (40C) and UVB light",1,25,35,20,50,50,500,0,1000);
        a = save("Leopard Gecko","Eublepharis macularius","Exotic","Leopard Gecko","https://upload.wikimedia.org/wikipedia/commons/thumb/c/cf/Eublepharis_macularius_12.jpg/800px-Eublepharis_macularius_12.jpg",
                "Terrariums","Middle East","15–20 years","Live insects","Low","Low","Low","Nocturnal, needs belly heat",1,22,32,30,60,100,500,0,1500);
        a = save("Ball Python","Python regius","Exotic","Ball Python","https://upload.wikimedia.org/wikipedia/commons/thumb/8/86/Ball_python.jpg/800px-Ball_python.jpg",
                "Terrariums","Africa","20–30 years","Rodents","Low","Low","Low","Docile, needs humidity box for shedding",2,25,32,50,70,500,1500,0,1000);
        a = save("Corn Snake","Pantherophis guttatus","Exotic","Corn Snake","https://upload.wikimedia.org/wikipedia/commons/thumb/e/e4/Corn_Snake_%28Pantherophis_guttatus%29.jpg/800px-Corn_Snake_%28Pantherophis_guttatus%29.jpg",
                "Terrariums","USA","15–20 years","Rodents","Low","Low","Low","Excellent beginner snake, escape artists",1,22,30,40,60,400,1200,0,1500);
        a = save("Red-eared Slider","Trachemys scripta elegans","Exotic","Slider Turtle","https://upload.wikimedia.org/wikipedia/commons/thumb/9/96/RedEaredSlider05.jpg/800px-RedEaredSlider05.jpg",
                "Aquariums, ponds","USA","20–30 years","Aquatic pellets, veggies","Water","Low","Low","Needs large tank, strong filter, UVB basking",2,20,28,60,95,800,3000,0,1000);
        a = save("Chilean Rose Tarantula","Grammostola rosea","Exotic","Tarantula","https://upload.wikimedia.org/wikipedia/commons/thumb/7/77/Grammostola_rosea_%28Chilean_rose_hair_tarantula%29.jpg/800px-Grammostola_rosea_%28Chilean_rose_hair_tarantula%29.jpg",
                "Small terrariums","Chile","15–20 years","Crickets, roaches","Low","Low","Low","Docile, venomous (mild), keep dry",0.1,20,26,40,60,100,500,0,1500);
        a = save("Axolotl","Ambystoma mexicanum","Aquaculture","Axolotl","https://upload.wikimedia.org/wikipedia/commons/thumb/5/52/Axolotl_in_aquarium.jpg/800px-Axolotl_in_aquarium.jpg",
                "Aquariums","Mexico","10–15 years","Worms, pellets","Water","Low","Low","Fully aquatic, requires cold water (max 20C)",0.2,14,20,80,100,1000,3000,2000,3000);
        a = save("Siamese Fighting Fish","Betta splendens","Aquaculture","Betta","https://upload.wikimedia.org/wikipedia/commons/thumb/8/87/Betta_splendens.jpg/800px-Betta_splendens.jpg",
                "Aquariums","Thailand","3–5 years","Betta pellets, bloodworms","Water","Low","Low","Males must be kept solitary",0.1,24,28,80,100,1000,3000,0,500);
        a = save("Guppy","Poecilia reticulata","Aquaculture","Guppy","https://upload.wikimedia.org/wikipedia/commons/thumb/3/36/Guppy_Poecilia_reticulata_male.jpg/800px-Guppy_Poecilia_reticulata_male.jpg",
                "Aquariums","South America","2–3 years","Flakes, micro pellets","Water","Low","Low","Livebearers, reproduce rapidly",0.01,22,28,80,100,1000,3000,0,1000);
        a = save("Goldfish","Carassius auratus","Aquaculture","Goldfish","https://upload.wikimedia.org/wikipedia/commons/thumb/3/36/Goldfish_in_aquarium.jpg/800px-Goldfish_in_aquarium.jpg",
                "Aquariums, ponds","China","10–15 years","Goldfish pellets, veggies","Water","Low","Low","Produces high waste, cold water tolerant",0.5,10,24,80,100,1000,3000,0,2000);
        a = save("Rainbow Trout","Oncorhynchus mykiss","Aquaculture","Trout","https://upload.wikimedia.org/wikipedia/commons/thumb/f/f6/Rainbow_trout.jpg/800px-Rainbow_trout.jpg",
                "Cold rivers, ponds","North America","4–6 years","Fish pellets, insects","Water","Low","Low","Requires cold, highly oxygenated water",2,5,15,80,100,1000,3000,0,3000);
        a = save("Siamese Cat","Felis catus","Pet","Siamese","https://upload.wikimedia.org/wikipedia/commons/thumb/2/25/Siam_lilacpoint.jpg/800px-Siam_lilacpoint.jpg",
                "Indoor homes","Thailand","15–20 years","High protein cat food","Medium","Low","Low","Vocal, social, heat tolerant",20,15,35,40,75,200,1500,0,1500);
        a = save("Bichon Frise","Canis lupus familiaris","Pet","Bichon","https://upload.wikimedia.org/wikipedia/commons/thumb/9/93/Bichon_Fris%C3%A9_-_Id%C3%A9fix.jpg/800px-Bichon_Fris%C3%A9_-_Id%C3%A9fix.jpg",
                "Indoor homes","Spain/Belgium","12–15 years","Small kibble","Low","Low","Medium","Hypoallergenic coat, needs grooming",7,10,26,40,70,200,1200,0,1500);
        a = save("Chow Chow","Canis lupus familiaris","Pet","Chow Chow","https://upload.wikimedia.org/wikipedia/commons/thumb/4/4c/ChowChow2.jpg/800px-ChowChow2.jpg",
                "Fenced yards","China","9–15 years","Quality dog food","Low","Low","Low","Extremely heat sensitive due to thick coat",25,-10,20,30,60,300,1000,0,1500);

        System.out.println("Seeded a total of 100 animals successfully!");
    }
}
