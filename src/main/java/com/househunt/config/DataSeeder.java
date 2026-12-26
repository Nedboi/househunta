package com.househunt.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.househunt.model.entity.*;
import com.househunt.model.enums.*;
import com.househunt.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

        private final UserRepository userRepository;
        private final PropertyRepository propertyRepository;
        private final LandlordProfileRepository landlordProfileRepository;
        private final LocationRepository locationRepository;
        private final PasswordEncoder passwordEncoder;
        private final ObjectMapper objectMapper = new ObjectMapper();

        private static final String[] LAGOS_AREAS = {
                        "Ikeja", "Lekki", "Victoria Island", "Ikoyi", "Yaba",
                        "Surulere", "Gbagada", "Maryland", "Ojodu", "Magodo",
                        "Apapa", "Festac Town", "Mushin", "Agege", "Ikorodu",
                        "Epe", "Badagry", "Ajah", "Sangotedo", "Chevron Drive",
                        "VGC", "Ilupeju", "Oshodi", "Isolo", "Amuwo Odofin",
                        "Satellite Town", "Ketu", "Ojota", "Allen Avenue", "Wuse"
        };

        private static final String[] STREET_NAMES = {
                        "Adetokunbo Ademola Street", "Awolowo Road", "Herbert Macaulay Way",
                        "Ozumba Mbadiwe Avenue", "Ahmadu Bello Way", "Sanusi Fafunwa Street",
                        "Adeola Odeku Street", "Kofo Abayomi Street", "Bourdillon Road",
                        "Keffi Street", "Admiralty Way", "Fola Osibo Road",
                        "Jide Kosoko Street", "Obafemi Awolowo Way", "Ikorodu Road",
                        "Lagos-Abeokuta Expressway", "Agege Motor Road", "Bode Thomas Street",
                        "Randle Avenue", "Tejuoso Street"
        };

        private static final PropertyType[] PROPERTY_TYPES = {
                        PropertyType.APARTMENT, PropertyType.HOUSE, PropertyType.CONDO,
                        PropertyType.TOWNHOUSE, PropertyType.STUDIO
        };

        private static final String[] AMENITIES_LIST = {
                        "24/7 Power Supply", "Security", "Parking Space", "Water Treatment",
                        "Swimming Pool", "Gym", "Elevator", "CCTV", "BQ", "Garden"
        };

        private static final String[] FIRST_NAMES = {
                        "Emeka", "Tunde", "Chidi", "Ngozi", "Funke", "Kemi", "Bayo", "Seun",
                        "Amaka", "Femi", "Yemi", "Chisom", "Obinna", "Sola", "Tobi", "Adaeze",
                        "Ola", "Uche", "Gbenga", "Ifeanyi", "Blessing", "Chukwu", "Ade", "Nkem",
                        "Rotimi", "Dupe", "Kunle", "Zainab", "Taiwo", "Bisi", "Kayode", "Ifeoma",
                        "Lanre", "Chinwe", "Wale", "Aisha", "Bolaji", "Nneka", "Damilola", "Ejike",
                        "Shade", "Ike", "Uju", "Dotun", "Nkechi", "Chika", "Toyin", "Fola",
                        "Musa", "Halima", "Hakeem", "Bunmi", "Deola", "Ayo", "Ibi", "Chibundo",
                        "Titi", "Obi", "Gbemi", "Nonso", "Yetunde", "Edet", "Tope", "Ebele",
                        "Kolade", "Chidera", "Fisayo", "Remi", "Goke", "Chibuike", "Onyeka",
                        "Feyi", "Moyo", "Obafemi", "Adunni", "Chidi", "Bello", "Lolade",
                        "Uzo", "Dayo", "Ngwu", "Jide", "Oluchi", "Tutu", "Efemena",
                        "Hauwa", "Omotunde", "Okeke", "Esosa", "Uzor", "Morenike", "Ehi",
                        "Iminabo", "Okon", "Abiola", "Kola", "Agatha", "Dike", "Olubunmi",
                        "Nana", "Sade"
        };

        private static final String[] LAST_NAMES = {
                        "Okafor", "Adeleke", "Nwosu", "Adeyemi", "Eze", "Balogun", "Okonkwo",
                        "Fashola", "Chukwu", "Abubakar", "Ogundimu", "Nnaji", "Adebayo",
                        "Obaseki", "Obi", "Amadi", "Bakare", "Dike", "Lawal", "Osagie",
                        "Oyelaran", "Nnamdi", "Adesanya", "Ekwueme", "Olawale", "Igwe",
                        "Awolowo", "Nzegwu", "Onwudiwe", "Olufemi"
        };

        /**
         * When true the sample data is seeded after the web server is up, on a
         * background thread. This keeps startup fast (Tomcat binds immediately) so
         * Render's port probe succeeds, and avoids a big in-memory transaction
         * spike during cold start on small (512MB) hosts.
         */
        @Value("${app.data-seeding.enabled:true}")
        private boolean seedEnabled;

        @Value("${app.data-seeding.delay-ms:5000}")
        private long seedDelayMs;

        @Override
        public void run(String... args) {
                if (!seedEnabled) {
                        System.out.println("Data seeding disabled (app.data-seeding.enabled=false). Skipping seed.");
                        return;
                }
                if (propertyRepository.count() > 0) {
                        System.out.println("Data already exists. Skipping seed.");
                        return;
                }

                // Seed in the background so startup/port binding is not blocked by
                // the (large) insert work. See app.data-seeding.delay-ms.
                Thread seeder = new Thread(() -> {
                        try {
                                Thread.sleep(seedDelayMs);
                                System.out.println("Starting background data seeding...");
                                seedLocations();
                                seedLandlordsAndProperties();
                                System.out.println("Data seeding completed successfully!");
                        } catch (Throwable t) {
                                System.err.println("Background data seeding failed: " + t.getMessage());
                                t.printStackTrace();
                        }
                }, "househunt-data-seeder");
                seeder.setDaemon(true);
                seeder.start();
        }

        private void seedLocations() {
                System.out.println("Seeding Lagos locations...");

                Location lagosState = locationRepository.findByNameAndCityAndState("Lagos", "Lagos", "Lagos")
                                .orElseGet(() -> locationRepository.save(
                                                Location.builder()
                                                                .name("Lagos")
                                                                .city("Lagos")
                                                                .state("Lagos")
                                                                .isActive(true)
                                                                .build()));

                for (String area : LAGOS_AREAS) {
                        locationRepository.findByNameAndCityAndState(area, "Lagos", "Lagos")
                                        .orElseGet(() -> locationRepository.save(
                                                        Location.builder()
                                                                        .name(area)
                                                                        .city("Lagos")
                                                                        .state("Lagos")
                                                                        .parent(lagosState)
                                                                        .isActive(true)
                                                                        .build()));
                }

                System.out.println("Seeded " + (LAGOS_AREAS.length + 1) + " locations");
        }

        /**
         * Seeds 100 landlords, each with exactly 1 property = 100 landlords + 100
         * properties.
         */
        private void seedLandlordsAndProperties() {
                System.out.println("Seeding 100 landlords with 1 property each (100 total properties)...");

                Random random = new Random(42);

                for (int i = 1; i <= 100; i++) {
                        String email = "landlord" + i + "@househunt.ng";
                        String firstName = FIRST_NAMES[(i - 1) % FIRST_NAMES.length];
                        String lastName = LAST_NAMES[(i - 1) % LAST_NAMES.length];
                        String phone = "+23480" + String.format("%08d", 10000000 + i);

                        final int idx = i;
                        final String fn = firstName;
                        final String ln = lastName;
                        final String ph = phone;

                        User landlord = userRepository.findByEmail(email).orElseGet(() -> {
                                User newUser = User.builder()
                                                .email(email)
                                                .passwordHash(passwordEncoder.encode("Password123!"))
                                                .role(UserRole.LANDLORD)
                                                .authProvider("LOCAL")
                                                .isActive(true)
                                                .build();
                                return userRepository.save(newUser);
                        });

                        landlordProfileRepository.findByUserId(landlord.getId()).orElseGet(() -> {
                                LandlordProfile profile = LandlordProfile.builder()
                                                .user(landlord)
                                                .firstName(fn)
                                                .lastName(ln)
                                                .phone(ph)
                                                .companyName(fn + " " + ln + " Properties")
                                                .isVerified(idx % 4 == 0)
                                                .kycStatus(idx % 4 == 0
                                                                ? LandlordProfile.KycStatus.APPROVED
                                                                : LandlordProfile.KycStatus.PENDING)
                                                .build();
                                return landlordProfileRepository.save(profile);
                        });

                        // One property per landlord
                        createProperty(landlord, random, i);
                }

                System.out.println("Seeded 100 landlords and 100 properties.");
        }

        private void createProperty(User landlord, Random random, int landlordNum) {
                try {
                        String area = LAGOS_AREAS[random.nextInt(LAGOS_AREAS.length)];
                        String street = STREET_NAMES[random.nextInt(STREET_NAMES.length)];
                        PropertyType type = PROPERTY_TYPES[random.nextInt(PROPERTY_TYPES.length)];

                        int bedrooms = random.nextInt(5) + 1;
                        BigDecimal bathrooms = new BigDecimal(random.nextInt(4) + 1);

                        // Rent: 500,000 – 3,000,000 NGN / year (realistic Lagos range)
                        BigDecimal rent = new BigDecimal((random.nextInt(50) + 10) * 50000L);
                        BigDecimal deposit = rent.multiply(new BigDecimal("0.5"));

                        List<String> amenities = new ArrayList<>();
                        int numAmenities = random.nextInt(5) + 2;
                        for (int a = 0; a < numAmenities; a++) {
                                String amenity = AMENITIES_LIST[random.nextInt(AMENITIES_LIST.length)];
                                if (!amenities.contains(amenity)) {
                                        amenities.add(amenity);
                                }
                        }

                        // Diverse Unsplash property images
                        String[] imagePool = {
                                        "https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?w=800",
                                        "https://images.unsplash.com/photo-1564013799919-ab600027ffc6?w=800",
                                        "https://images.unsplash.com/photo-1570129477492-45c003edd2be?w=800",
                                        "https://images.unsplash.com/photo-1512917774080-9991f1c4c750?w=800",
                                        "https://images.unsplash.com/photo-1493809842364-78817add7ffb?w=800",
                                        "https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?w=800",
                                        "https://images.unsplash.com/photo-1583608205776-bfd35f0d9f83?w=800",
                                        "https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=800"
                        };
                        int imgStart = random.nextInt(imagePool.length);
                        List<String> images = Arrays.asList(
                                        imagePool[imgStart % imagePool.length],
                                        imagePool[(imgStart + 1) % imagePool.length],
                                        imagePool[(imgStart + 2) % imagePool.length]);

                        String typeName = type.name().charAt(0) + type.name().substring(1).toLowerCase();

                        BigDecimal lat = new BigDecimal("6.5244")
                                        .add(new BigDecimal(random.nextDouble() * 0.15 - 0.075)
                                                        .setScale(6, RoundingMode.HALF_UP));
                        BigDecimal lon = new BigDecimal("3.3792")
                                        .add(new BigDecimal(random.nextDouble() * 0.15 - 0.075)
                                                        .setScale(6, RoundingMode.HALF_UP));

                        Property property = Property.builder()
                                        .landlord(landlord)
                                        .title(bedrooms + "-Bed " + typeName + " in " + area + ", Lagos")
                                        .description("Beautiful " + bedrooms + "-bedroom " + type.name().toLowerCase()
                                                        + " located in the heart of " + area
                                                        + ". Features modern amenities, 24/7 power supply, and excellent security. "
                                                        + "Close to major roads, schools, and shopping centres. "
                                                        + "Available immediately for qualified tenants.")
                                        .propertyType(type)
                                        .addressLine1((random.nextInt(100) + 1) + " " + street)
                                        .addressLine2(area)
                                        .city("Lagos")
                                        .state("Lagos")
                                        .zipCode("1000" + String.format("%02d", random.nextInt(100)))
                                        .latitude(lat)
                                        .longitude(lon)
                                        .bedrooms(bedrooms)
                                        .bathrooms(bathrooms)
                                        .squareFeet(random.nextInt(2000) + 400)
                                        .rentAmount(rent)
                                        .depositAmount(deposit)
                                        .amenities(objectMapper.writeValueAsString(amenities))
                                        .hasParking(random.nextBoolean())
                                        .hasAc(random.nextBoolean())
                                        .hasFurnished(random.nextBoolean())
                                        .petFriendly(random.nextInt(5) == 0)
                                        .images(objectMapper.writeValueAsString(images))
                                        .isAvailable(true)
                                        .maxMatches(10)
                                        .currentMatches(0)
                                        .availableFrom(LocalDate.now().plusDays(random.nextInt(44) + 1))
                                        .listingStatus(ListingStatus.ACTIVE)
                                        .applicationDeadline(LocalDate.now().plusDays(45))
                                        .build();

                        propertyRepository.save(property);

                } catch (Exception e) {
                        System.err.println(
                                        "Error creating property for landlord " + landlordNum + ": " + e.getMessage());
                        e.printStackTrace();
                }
        }
}
