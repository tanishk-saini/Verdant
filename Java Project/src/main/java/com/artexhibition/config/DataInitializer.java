package com.artexhibition.config;

import com.artexhibition.model.*;
import com.artexhibition.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ArtworkRepository artworkRepository;
    private final ExhibitionRepository exhibitionRepository;
    private final ExhibitionArtworkRepository exhibitionArtworkRepository;
    private final AuctionRepository auctionRepository;
    private final BidRepository bidRepository;
    private final PurchaseRepository purchaseRepository;
    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final NegotiationOfferRepository negotiationOfferRepository;
    private final NotificationRepository notificationRepository;
    private final SystemSettingRepository systemSettingRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            UserRepository userRepository,
            CategoryRepository categoryRepository,
            ArtworkRepository artworkRepository,
            ExhibitionRepository exhibitionRepository,
            ExhibitionArtworkRepository exhibitionArtworkRepository,
            AuctionRepository auctionRepository,
            BidRepository bidRepository,
            PurchaseRepository purchaseRepository,
            ConversationRepository conversationRepository,
            MessageRepository messageRepository,
            NegotiationOfferRepository negotiationOfferRepository,
            NotificationRepository notificationRepository,
            SystemSettingRepository systemSettingRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.artworkRepository = artworkRepository;
        this.exhibitionRepository = exhibitionRepository;
        this.exhibitionArtworkRepository = exhibitionArtworkRepository;
        this.auctionRepository = auctionRepository;
        this.bidRepository = bidRepository;
        this.purchaseRepository = purchaseRepository;
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.negotiationOfferRepository = negotiationOfferRepository;
        this.notificationRepository = notificationRepository;
        this.systemSettingRepository = systemSettingRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return; // Data already initialized
        }

        System.out.println("Initializing Art Exhibition sample database...");

        // 1. Create System Settings
        systemSettingRepository.save(new SystemSetting("platform_name", "Verdant Gallery - Online Art Platform", "Platform title"));
        systemSettingRepository.save(new SystemSetting("commission_fee", "10%", "Standard gallery curation fee"));
        systemSettingRepository.save(new SystemSetting("payout_terms", "Net-14 via Bank Wire / ACH", "Artist settlement policy"));
        systemSettingRepository.save(new SystemSetting("curation_guidelines", "All artwork must be original and adhere to community guidelines.", "Moderation standards"));

        // 2. Create Categories
        Category catOil = categoryRepository.save(new Category("Oil Painting", "oil-painting", "Classical and contemporary oil on canvas works with rich textures and enduring pigments.", 1));
        Category catAcrylic = categoryRepository.save(new Category("Modern Acrylic", "modern-acrylic", "Dynamic acrylic compositions featuring vibrant pigments and bold gestural brushwork.", 2));
        Category catSculpture = categoryRepository.save(new Category("Contemporary Sculpture", "sculpture", "Three-dimensional sculptural art crafted in bronze, stone, ceramic, and cast metal.", 3));
        Category catPhoto = categoryRepository.save(new Category("Fine Art Photography", "photography", "Limited edition archival photographic prints capturing evocative light, structure, and human form.", 4));
        Category catDigital = categoryRepository.save(new Category("Digital & Generative", "digital-art", "Modern digital media, algorithmic compositions, and contemporary high-resolution vector artwork.", 5));
        Category catPrints = categoryRepository.save(new Category("Minimalist Prints", "prints", "Hand-pulled relief prints, lithographs, and silkscreen editions focusing on form and space.", 6));

        // 3. Create Users
        User admin = new User("Curation Admin", "admin@artexhibition.com", passwordEncoder.encode("admin123"), Role.ROLE_ADMIN);
        admin.setBio("Chief Curator and Platform Moderator overseeing international contemporary collections.");
        admin.setLocation("London, UK");
        admin.setAvatarUrl(createAvatarSvg("CA", "#047857"));
        admin = userRepository.save(admin);

        User artistElena = new User("Elena Rostova", "elena.rostova@art.com", passwordEncoder.encode("password123"), Role.ROLE_ARTIST);
        artistElena.setBio("Award-winning painter exploring atmospheric landscapes, mist, and the quiet tensions of Scandinavian wilderness.");
        artistElena.setLocation("Stockholm, Sweden");
        artistElena.setWebsite("https://elenarostova-studio.art");
        artistElena.setAvatarUrl(createAvatarSvg("ER", "#065f46"));
        artistElena = userRepository.save(artistElena);

        User artistMarcus = new User("Marcus Chen", "marcus.chen@art.com", passwordEncoder.encode("password123"), Role.ROLE_ARTIST);
        artistMarcus.setBio("Sculptor and spatial designer working with patinated bronze, raw travertine, and architectural geometry.");
        artistMarcus.setLocation("Kyoto / Vancouver");
        artistMarcus.setWebsite("https://marcuschen-studio.com");
        artistMarcus.setAvatarUrl(createAvatarSvg("MC", "#1e293b"));
        artistMarcus = userRepository.save(artistMarcus);

        User artistSophia = new User("Sophia Alvarez", "sophia.alvarez@art.com", passwordEncoder.encode("password123"), Role.ROLE_ARTIST);
        artistSophia.setBio("Digital artist and creative coder exploring generative geometry, light refraction, and minimalist optical compositions.");
        artistSophia.setLocation("Barcelona, Spain");
        artistSophia.setWebsite("https://sophiaalvarez.design");
        artistSophia.setAvatarUrl(createAvatarSvg("SA", "#0f766e"));
        artistSophia = userRepository.save(artistSophia);

        User artistJulian = new User("Julian Vane", "julian.vane@art.com", passwordEncoder.encode("password123"), Role.ROLE_ARTIST);
        artistJulian.setBio("Fine art photographer documenting brutalist architecture, maritime stillness, and nocturnal urban topography.");
        artistJulian.setLocation("Berlin, Germany");
        artistJulian.setWebsite("https://julianvane-photo.de");
        artistJulian.setAvatarUrl(createAvatarSvg("JV", "#334155"));
        artistJulian = userRepository.save(artistJulian);

        User collectorDavid = new User("David Miller", "david.miller@art.com", passwordEncoder.encode("password123"), Role.ROLE_COLLECTOR);
        collectorDavid.setBio("Private collector focusing on contemporary minimalism, monochromatic sculpture, and Nordic painting.");
        collectorDavid.setLocation("New York, USA");
        collectorDavid.setAvatarUrl(createAvatarSvg("DM", "#111827"));
        collectorDavid = userRepository.save(collectorDavid);

        User collectorOlivia = new User("Olivia Taylor", "olivia.taylor@art.com", passwordEncoder.encode("password123"), Role.ROLE_COLLECTOR);
        collectorOlivia.setBio("Art patron and independent design consultant actively acquiring emerging European digital and photographic prints.");
        collectorOlivia.setLocation("Geneva, Switzerland");
        collectorOlivia.setAvatarUrl(createAvatarSvg("OT", "#047857"));
        collectorOlivia = userRepository.save(collectorOlivia);

        // 4. Create Artworks
        Artwork art1 = createArtwork(
                "Solitude at Dusk",
                "A meditative atmospheric study of twilight settling over coastal marshlands. Painted in multiple translucent oil glazes on Belgian linen, achieving profound depth of light.",
                createArtSvg("Solitude at Dusk", "#1e293b", "#065f46", "#047857", "Oil Glaze"),
                artistElena, artistElena, catOil, "Oil on Belgian Linen", "90 x 120 cm", 2024,
                new BigDecimal("2800.00"), new BigDecimal("0.00"), ArtworkStatus.APPROVED, true, 142
        );

        Artwork art2 = createArtwork(
                "Nordic Horizon No. 7",
                "Minimalist horizon study capturing early winter mist and frost reflection across still glacial water. Emphasizes clean horizontal division and subtle color vibration.",
                createArtSvg("Nordic Horizon", "#0f172a", "#334155", "#10b981", "Landscape"),
                artistElena, artistElena, catOil, "Oil and cold wax on panel", "60 x 80 cm", 2024,
                new BigDecimal("1950.00"), new BigDecimal("10.00"), ArtworkStatus.APPROVED, true, 89
        );

        Artwork art3 = createArtwork(
                "Monolith in Travertine & Bronze",
                "Hand-carved porous Italian travertine paired with cast patinated bronze. Explores the tactile contrast between raw earthy stone and precise metallic planar geometry.",
                createArtSvg("Travertine Monolith", "#292524", "#78716c", "#059669", "Sculpture"),
                artistMarcus, artistMarcus, catSculpture, "Patinated bronze and Italian travertine", "45 x 30 x 25 cm", 2023,
                new BigDecimal("4200.00"), new BigDecimal("0.00"), ArtworkStatus.APPROVED, true, 210
        );

        Artwork art4 = createArtwork(
                "Equilibrium Study IV",
                "Counterbalanced cantilever sculpture cast in oxidized gunmetal and satin black steel. Self-supporting kinetic balance with subtle ambient resonance.",
                createArtSvg("Equilibrium IV", "#18181b", "#52525b", "#34d399", "Cast Metal"),
                artistMarcus, artistMarcus, catSculpture, "Oxidized bronze and forged steel", "55 x 40 x 30 cm", 2024,
                new BigDecimal("3600.00"), new BigDecimal("15.00"), ArtworkStatus.APPROVED, true, 95
        );

        Artwork art5 = createArtwork(
                "Prism & Void #12",
                "High-precision generative vector composition exploring optical diffusion, spectral gradients, and negative spatial compression. Museum archival giclée print on Hahnemühle cotton rag.",
                createArtSvg("Prism & Void #12", "#022c22", "#065f46", "#6ee7b7", "Generative"),
                artistSophia, artistSophia, catDigital, "Generative algorithm, 1/1 Archival Cotton Rag", "100 x 100 cm", 2024,
                new BigDecimal("1400.00"), new BigDecimal("0.00"), ArtworkStatus.APPROVED, true, 315
        );

        Artwork art6 = createArtwork(
                "Refraction Field in Emerald",
                "Calculated algorithmic lattice inspired by natural calcite crystal structures and sub-surface light dispersion. Rendered in ultra-high resolution.",
                createArtSvg("Refraction Field", "#064e3b", "#047857", "#a7f3d0", "Vector Art"),
                artistSophia, artistSophia, catDigital, "Digital master edition, Aluminium Dibond mount", "80 x 120 cm", 2024,
                new BigDecimal("1750.00"), new BigDecimal("5.00"), ArtworkStatus.APPROVED, true, 180
        );

        Artwork art7 = createArtwork(
                "Brutalist Shadow: Barbican Pillar",
                "Architectural fine art silver gelatin photograph capturing morning sun slashing across bush-hammered concrete textures. Archival selenium toned print.",
                createArtSvg("Brutalist Shadow", "#171717", "#404040", "#a3a3a3", "Silver Gelatin"),
                artistJulian, artistJulian, catPhoto, "Silver gelatin archival print, ed. 5 of 15", "70 x 50 cm", 2023,
                new BigDecimal("1100.00"), new BigDecimal("0.00"), ArtworkStatus.APPROVED, true, 164
        );

        Artwork art8 = createArtwork(
                "Baltic Sea at 04:00 AM",
                "Long exposure monochromatic photograph capturing the absolute silence of northern waters before sunrise. Deep shadow fidelity and soft specular gradation.",
                createArtSvg("Baltic at 04:00", "#09090b", "#27272a", "#10b981", "Long Exposure"),
                artistJulian, artistJulian, catPhoto, "Piezography carbon print on Japanese Washi", "80 x 110 cm", 2024,
                new BigDecimal("1650.00"), new BigDecimal("0.00"), ArtworkStatus.APPROVED, true, 220
        );

        Artwork art9 = createArtwork(
                "Resonance in Forest Green",
                "Large-scale energetic acrylic canvas incorporating raw mineral pigment, sand texture, and broad palette knife impasto sweeps.",
                createArtSvg("Resonance in Green", "#052e16", "#14532d", "#22c55e", "Acrylic & Mineral"),
                artistElena, artistElena, catAcrylic, "Acrylic and mineral pigment on raw linen", "120 x 150 cm", 2024,
                new BigDecimal("3400.00"), new BigDecimal("0.00"), ArtworkStatus.AUCTION_LISTED, false, 410
        );

        Artwork art10 = createArtwork(
                "Linear Composition in Slate",
                "Minimalist intaglio print on handmade French Arches paper. A study of parallel lines, spatial tension, and embossed paper relief.",
                createArtSvg("Linear Slate", "#1f2937", "#4b5563", "#10b981", "Intaglio Print"),
                artistMarcus, artistMarcus, catPrints, "Intaglio etching on Arches 300gsm, 1/20", "50 x 50 cm", 2024,
                new BigDecimal("850.00"), new BigDecimal("0.00"), ArtworkStatus.APPROVED, true, 78
        );

        Artwork art11 = createArtwork(
                "Urban Nocturne No. 3",
                "Unpublished nocturnal street study submitted for curation. Awaiting administrative review.",
                createArtSvg("Urban Nocturne", "#18181b", "#27272a", "#10b981", "Pending Review"),
                artistJulian, artistJulian, catPhoto, "Archival pigment print", "60 x 90 cm", 2024,
                new BigDecimal("1250.00"), new BigDecimal("0.00"), ArtworkStatus.PENDING_APPROVAL, true, 12
        );

        // Sold Artwork with collector ownership
        Artwork art12 = createArtwork(
                "Silent Geometry in Olive",
                "An iconic acrylic on unprimed canvas purchased by David Miller during the spring collector preview.",
                createArtSvg("Silent Geometry", "#14532d", "#15803d", "#86efac", "Private Collection"),
                artistElena, collectorDavid, catAcrylic, "Acrylic on unprimed canvas", "100 x 100 cm", 2023,
                new BigDecimal("2200.00"), new BigDecimal("0.00"), ArtworkStatus.SOLD, false, 320
        );

        // 5. Create Virtual Exhibitions
        LocalDateTime now = LocalDateTime.now();

        Exhibition exActive = new Exhibition();
        exActive.setTitle("Echoes of Nature: Contemporary Landscapes");
        exActive.setDescription("An international virtual showcase investigating how modern painters, sculptors, and digital artists interpret organic terrain, atmospheric light, and planetary stillness.");
        exActive.setCuratorStatement("In an era of relentless acceleration, 'Echoes of Nature' gathers works that demand contemplation. The participating artists utilize traditional glazes, architectural stone, and algorithmic light to synthesize modern perceptions of wilderness.");
        exActive.setCoverImageUrl(createCoverSvg("Echoes of Nature", "Contemporary Landscapes", "#064e3b", "#047857"));
        exActive.setStartDate(now.minusDays(5));
        exActive.setEndDate(now.plusDays(25));
        exActive.setStatus(ExhibitionStatus.ACTIVE);
        exActive.setLocationType("Virtual Curated Hall Alpha");
        exActive = exhibitionRepository.save(exActive);

        Exhibition exUpcoming = new Exhibition();
        exUpcoming.setTitle("Monochrome & Shadow: Modern Fine Art");
        exUpcoming.setDescription("A rigorous monochromatic exploration uniting fine art silver photography, relief printmaking, and cast bronze sculpture.");
        exUpcoming.setCuratorStatement("Stripping away the chromatic spectrum reveals the fundamental anatomy of art: texture, contrast, geometry, and spatial void. Featuring invited European sculptors and lens-based artists.");
        exUpcoming.setCoverImageUrl(createCoverSvg("Monochrome & Shadow", "Modern Fine Art", "#18181b", "#27272a"));
        exUpcoming.setStartDate(now.plusDays(7));
        exUpcoming.setEndDate(now.plusDays(37));
        exUpcoming.setStatus(ExhibitionStatus.UPCOMING);
        exUpcoming.setLocationType("Virtual Curated Hall Beta");
        exUpcoming = exhibitionRepository.save(exUpcoming);

        Exhibition exPast = new Exhibition();
        exPast.setTitle("Luminescence: Digital Art Biennale");
        exPast.setDescription("The inaugural online biennale dedicated to generative algorithms, digital optical experiments, and computational aesthetics.");
        exPast.setCuratorStatement("Curated collection of 1/1 generative masterpieces and high-dimension optical render series.");
        exPast.setCoverImageUrl(createCoverSvg("Luminescence", "Digital Art Biennale", "#022c22", "#0f766e"));
        exPast.setStartDate(now.minusDays(45));
        exPast.setEndDate(now.minusDays(10));
        exPast.setStatus(ExhibitionStatus.PAST);
        exPast.setLocationType("Virtual Archive Hall");
        exPast = exhibitionRepository.save(exPast);

        // Link Artworks into Exhibitions
        exhibitionArtworkRepository.save(new ExhibitionArtwork(exActive, art1, artistElena, SubmissionStatus.APPROVED));
        exhibitionArtworkRepository.save(new ExhibitionArtwork(exActive, art2, artistElena, SubmissionStatus.APPROVED));
        exhibitionArtworkRepository.save(new ExhibitionArtwork(exActive, art3, artistMarcus, SubmissionStatus.APPROVED));
        exhibitionArtworkRepository.save(new ExhibitionArtwork(exActive, art6, artistSophia, SubmissionStatus.APPROVED));

        exhibitionArtworkRepository.save(new ExhibitionArtwork(exUpcoming, art7, artistJulian, SubmissionStatus.APPROVED));
        exhibitionArtworkRepository.save(new ExhibitionArtwork(exUpcoming, art8, artistJulian, SubmissionStatus.APPROVED));
        exhibitionArtworkRepository.save(new ExhibitionArtwork(exUpcoming, art10, artistMarcus, SubmissionStatus.APPROVED));

        exhibitionArtworkRepository.save(new ExhibitionArtwork(exPast, art5, artistSophia, SubmissionStatus.APPROVED));

        // 6. Create Active Auction with Bids
        Auction auctionActive = new Auction();
        auctionActive.setTitle("Original Masterpiece: Resonance in Forest Green");
        auctionActive.setDescription("Exclusive live online auction for Elena Rostova's seminal large-scale canvas 'Resonance in Forest Green' (120 x 150 cm). Features rich raw mineral texture and museum-grade custom framing.");
        auctionActive.setArtwork(art9);
        auctionActive.setSeller(artistElena);
        auctionActive.setStartingPrice(new BigDecimal("2500.00"));
        auctionActive.setReservePrice(new BigDecimal("3000.00"));
        auctionActive.setMinBidIncrement(new BigDecimal("50.00"));
        auctionActive.setCurrentHighestBid(new BigDecimal("3150.00"));
        auctionActive.setHighestBidder(collectorOlivia);
        auctionActive.setBidCount(4);
        auctionActive.setStartTime(now.minusHours(18));
        auctionActive.setEndTime(now.plusHours(30));
        auctionActive.setStatus(AuctionStatus.ACTIVE);
        auctionActive.setSettled(false);
        auctionActive = auctionRepository.save(auctionActive);

        // Bids on active auction
        bidRepository.save(new Bid(auctionActive, collectorDavid, new BigDecimal("2500.00")));
        bidRepository.save(new Bid(auctionActive, collectorOlivia, new BigDecimal("2700.00")));
        bidRepository.save(new Bid(auctionActive, collectorDavid, new BigDecimal("2900.00")));
        Bid topBid = new Bid(auctionActive, collectorOlivia, new BigDecimal("3150.00"));
        topBid.setWinning(true);
        bidRepository.save(topBid);

        // 7. Create Past Purchase Record
        Purchase samplePurchase = new Purchase();
        samplePurchase.setOrderNumber("ORD-DEMO-8492");
        samplePurchase.setArtwork(art12);
        samplePurchase.setBuyer(collectorDavid);
        samplePurchase.setSeller(artistElena);
        samplePurchase.setPricePaid(new BigDecimal("2200.00"));
        samplePurchase.setPlatformFee(new BigDecimal("220.00"));
        samplePurchase.setSellerPayout(new BigDecimal("1980.00"));
        samplePurchase.setPurchaseType("DIRECT_SALE");
        samplePurchase.setPaymentStatus(PaymentStatus.SIMULATED_SUCCESS);
        samplePurchase.setPaymentReference("SIM-TX-984320491823");
        samplePurchase.setPurchaseDate(now.minusDays(12));
        samplePurchase.setBillingName(collectorDavid.getFullName());
        samplePurchase.setBillingEmail(collectorDavid.getEmail());
        purchaseRepository.save(samplePurchase);

        // 8. Create Sample Conversation and Price Negotiation
        Conversation conv = new Conversation(art1, collectorDavid, artistElena);
        conv.setLastMessageAt(now.minusHours(3));
        conv = conversationRepository.save(conv);

        Message m1 = new Message(conv, collectorDavid, "Dear Elena, I am deeply impressed by 'Solitude at Dusk'. The handling of the coastal glazes is magnificent. Would you consider an offer of $2,450 for direct acquisition?");
        m1.setSentAt(now.minusDays(1));
        m1.setReadStatus(true);
        messageRepository.save(m1);

        NegotiationOffer offer = new NegotiationOffer();
        offer.setConversation(conv);
        offer.setArtwork(art1);
        offer.setOfferedBy(collectorDavid);
        offer.setOfferedTo(artistElena);
        offer.setOfferAmount(new BigDecimal("2450.00"));
        offer.setStatus(OfferStatus.ACCEPTED);
        offer.setNote("Respectful collector offer for direct gallery checkout.");
        offer.setCreatedAt(now.minusDays(1));
        offer.setRespondedAt(now.minusHours(5));
        offer = negotiationOfferRepository.save(offer);

        Message m2 = new Message(conv, artistElena, "Thank you very much David. I am delighted that the piece resonated with you. I would be happy to accept your offer of $2,450. You can proceed with the checkout at your convenience.");
        m2.setSentAt(now.minusHours(5));
        m2.setOffer(offer);
        m2.setReadStatus(true);
        messageRepository.save(m2);

        // 9. Initial Notifications
        notificationRepository.save(new Notification(
                collectorDavid,
                "Offer Accepted",
                "Elena Rostova accepted your negotiated offer of $2,450 for 'Solitude at Dusk'. You may now complete the acquisition in your Collector Dashboard.",
                "/collector-dashboard.html"
        ));
        notificationRepository.save(Notification.broadcast(
                null,
                "Exhibition Open",
                "The virtual curated exhibition 'Echoes of Nature: Contemporary Landscapes' is now live for public viewing.",
                "/exhibition-detail.html?id=" + exActive.getId()
        ));

        System.out.println("Art Exhibition sample database initialized successfully!");
    }

    private Artwork createArtwork(
            String title, String description, String imageUrl,
            User artist, User owner, Category category, String medium, String dimensions, int year,
            BigDecimal price, BigDecimal discountPercent, ArtworkStatus status, boolean forSale, long views
    ) {
        Artwork a = new Artwork();
        a.setTitle(title);
        a.setDescription(description);
        a.setImageUrl(imageUrl);
        a.setThumbnailUrl(imageUrl);
        a.setArtist(artist);
        a.setCurrentOwner(owner);
        a.setCategory(category);
        a.setMedium(medium);
        a.setDimensions(dimensions);
        a.setYearCreated(year);
        a.setOriginalPrice(price);
        a.setDiscountPercent(discountPercent);
        a.setStatus(status);
        a.setForSale(forSale);
        a.setViewsCount(views);
        a.setCreatedAt(LocalDateTime.now().minusDays(15));
        a.recalculateFinalPrice();
        return artworkRepository.save(a);
    }

    private String createArtSvg(String title, String bg1, String bg2, String accent, String tag) {
        String svg = "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 800 600' width='100%' height='100%'>"
                + "<rect width='800' height='600' fill='" + bg1 + "'/>"
                + "<circle cx='400' cy='280' r='200' fill='" + bg2 + "' opacity='0.7'/>"
                + "<rect x='150' y='180' width='500' height='260' fill='" + accent + "' opacity='0.35' transform='rotate(-4 400 300)' rx='8'/>"
                + "<path d='M100 450 Q 250 350 400 420 T 700 380 L 700 600 L 100 600 Z' fill='" + bg2 + "' opacity='0.85'/>"
                + "<line x1='120' y1='520' x2='680' y2='520' stroke='" + accent + "' stroke-width='1.5' stroke-dasharray='4,8'/>"
                + "<rect x='40' y='40' width='720' height='520' fill='none' stroke='" + accent + "' stroke-width='1' opacity='0.2'/>"
                + "<text x='60' y='550' font-family='sans-serif' font-size='16' fill='#FFFFFF' opacity='0.85' font-weight='500'>" + escapeXml(title) + "</text>"
                + "<rect x='640' y='535' width='100' height='22' rx='4' fill='" + accent + "' opacity='0.4'/>"
                + "<text x='690' y='550' font-family='sans-serif' font-size='11' fill='#FFFFFF' font-weight='600' text-anchor='middle'>" + escapeXml(tag) + "</text>"
                + "</svg>";
        return encodeSvgDataUri(svg);
    }

    private String createCoverSvg(String title, String subtitle, String bg, String accent) {
        String svg = "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 1200 600' width='100%' height='100%'>"
                + "<rect width='1200' height='600' fill='" + bg + "'/>"
                + "<rect x='100' y='80' width='1000' height='440' fill='none' stroke='" + accent + "' stroke-width='1' opacity='0.3'/>"
                + "<line x1='100' y1='300' x2='1100' y2='300' stroke='" + accent + "' stroke-width='1' opacity='0.2'/>"
                + "<circle cx='950' cy='300' r='160' fill='" + accent + "' opacity='0.25'/>"
                + "<text x='150' y='270' font-family='sans-serif' font-size='46' fill='#FFFFFF' font-weight='700' letter-spacing='-0.5'>" + escapeXml(title) + "</text>"
                + "<text x='150' y='340' font-family='sans-serif' font-size='22' fill='" + accent + "' font-weight='400' letter-spacing='1'>" + escapeXml(subtitle) + "</text>"
                + "<rect x='150' y='380' width='160' height='36' rx='4' fill='" + accent + "' opacity='0.3'/>"
                + "<text x='230' y='403' font-family='sans-serif' font-size='13' fill='#FFFFFF' font-weight='600' text-anchor='middle'>CURATED EXHIBITION</text>"
                + "</svg>";
        return encodeSvgDataUri(svg);
    }

    private String createAvatarSvg(String initials, String bg) {
        String svg = "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100'>"
                + "<rect width='100' height='100' rx='50' fill='" + bg + "'/>"
                + "<text x='50' y='60' font-family='sans-serif' font-size='36' fill='#FFFFFF' font-weight='600' text-anchor='middle'>" + initials + "</text>"
                + "</svg>";
        return encodeSvgDataUri(svg);
    }

    private String encodeSvgDataUri(String svg) {
        // URLEncoder encodes spaces as '+' for form data, which browsers treat literally in data: URIs
        return "data:image/svg+xml;utf8," + java.net.URLEncoder.encode(svg, java.nio.charset.StandardCharsets.UTF_8).replace("+", "%20");
    }

    private String escapeXml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&apos;");
    }
}
