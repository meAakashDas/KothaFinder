import fs from "node:fs";
import path from "node:path";
import process from "node:process";
import { fileURLToPath } from "node:url";
import admin from "firebase-admin";

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const ROOT_DIR = path.resolve(__dirname, "..");

const DATABASE_URL =
  process.env.FIREBASE_DATABASE_URL ||
  "https://kothafinder-1-default-rtdb.asia-southeast1.firebasedatabase.app";
const PROJECT_ID = process.env.GCLOUD_PROJECT || "kothafinder-1";

function loadLocalProperties() {
  const file = path.join(ROOT_DIR, "local.properties");
  const props = {};
  if (!fs.existsSync(file)) return props;
  for (const line of fs.readFileSync(file, "utf8").split(/\r?\n/)) {
    const trimmed = line.trim();
    if (!trimmed || trimmed.startsWith("#")) continue;
    const eq = trimmed.indexOf("=");
    if (eq > 0) {
      props[trimmed.slice(0, eq).trim()] = trimmed.slice(eq + 1).trim();
    }
  }
  return props;
}

const localProps = loadLocalProperties();
const BASE_TIME = 1764547200000;
const DAY = 86_400_000;

const DEMO_USERS = [
  {
    id: "kf_demo_admin_01",
    name: "KothaFinder Admin",
    email: localProps["demo.admin.email"] || "admin@kothafinder.example",
    password: process.env.DEMO_ADMIN_PASSWORD || localProps["demo.admin.password"] || "KothaAdmin#2026!",
    phone: "9800000000",
    role: "admin",
    isVerified: true,
    createdAt: BASE_TIME - 30 * DAY,
  },
  {
    id: "kf_demo_seeker_01",
    name: "Aarav Sharma",
    email: localProps["demo.seeker.email"] || "aarav.seeker@kothafinder.example",
    password: process.env.DEMO_SEEKER_PASSWORD || localProps["demo.seeker.password"] || "AaravSeek#2026!",
    phone: "9841100101",
    role: "seeker",
    isVerified: false,
    createdAt: BASE_TIME - 20 * DAY,
  },
  {
    id: "kf_demo_seeker_02",
    name: "Sita Karki",
    email: "sita.seeker@kothafinder.example",
    password: process.env.DEMO_SITA_PASSWORD || "SitaSeek#2026!",
    phone: "9841100102",
    role: "seeker",
    isVerified: false,
    createdAt: BASE_TIME - 18 * DAY,
  },
  {
    id: "kf_demo_seeker_03",
    name: "Rohan Thapa",
    email: "rohan.seeker@kothafinder.example",
    password: process.env.DEMO_ROHAN_PASSWORD || "RohanSeek#2026!",
    phone: "9841100103",
    role: "seeker",
    isVerified: false,
    createdAt: BASE_TIME - 15 * DAY,
  },
  {
    id: "kf_demo_owner_01",
    name: "Nischal Shrestha",
    email: localProps["demo.owner.email"] || "nischal.owner@kothafinder.example",
    password: process.env.DEMO_OWNER_PASSWORD || localProps["demo.owner.password"] || "NischalOwn#2026!",
    phone: "9851100201",
    role: "owner",
    isVerified: true,
    createdAt: BASE_TIME - 25 * DAY,
  },
  {
    id: "kf_demo_owner_02",
    name: "Priya Maharjan",
    email: "priya.owner@kothafinder.example",
    password: process.env.DEMO_PRIYA_PASSWORD || "PriyaOwn#2026!",
    phone: "9851100202",
    role: "owner",
    isVerified: true,
    createdAt: BASE_TIME - 24 * DAY,
  },
  {
    id: "kf_demo_owner_03",
    name: "Suman Adhikari",
    email: "suman.owner@kothafinder.example",
    password: process.env.DEMO_SUMAN_PASSWORD || "SumanOwn#2026!",
    phone: "9851100203",
    role: "owner",
    isVerified: false,
    createdAt: BASE_TIME - 22 * DAY,
  },
  {
    id: "kf_demo_owner_04",
    name: "Anisha Gurung",
    email: "anisha.owner@kothafinder.example",
    password: process.env.DEMO_ANISHA_PASSWORD || "AnishaOwn#2026!",
    phone: "9851100204",
    role: "owner",
    isVerified: true,
    createdAt: BASE_TIME - 21 * DAY,
  },
  {
    id: "kf_demo_owner_05",
    name: "Bikash Tamang",
    email: "bikash.owner@kothafinder.example",
    password: process.env.DEMO_BIKASH_PASSWORD || "BikashOwn#2026!",
    phone: "9851100205",
    role: "owner",
    isVerified: false,
    createdAt: BASE_TIME - 19 * DAY,
  },
];

const OWNERS_BY_ID = Object.fromEntries(DEMO_USERS.map((u) => [u.id, u]));

function buildRoom(spec) {
  const owner = OWNERS_BY_ID[spec.ownerId];
  return {
    id: spec.id,
    ownerId: owner.id,
    ownerName: owner.name,
    ownerPhone: owner.phone,
    ownerVerified: owner.isVerified,
    title: spec.title,
    area: spec.area,
    address: spec.address,
    nearbyLandmark: spec.nearbyLandmark,
    roomType: spec.roomType,
    monthlyRent: spec.monthlyRent,
    deposit: spec.deposit,
    estimatedUtilities: spec.estimatedUtilities,
    waterSupply: spec.waterSupply,
    parking: spec.parking,
    furnished: spec.furnished,
    wifiAvailable: spec.wifiAvailable,
    attachedBathroom: spec.attachedBathroom,
    kitchenAvailable: spec.kitchenAvailable,
    description: spec.description,
    imageUrl: spec.imageUrl,
    isAvailable: true,
    status: spec.status,
    adminNote: spec.adminNote || "",
    createdAt: spec.ts,
    updatedAt: spec.ts,
  };
}

const DEMO_ROOMS = [
  buildRoom({
    id: "kf_demo_room_01",
    ownerId: "kf_demo_owner_01",
    title: "Sunny Single Room near Baneshwor Chowk",
    area: "New Baneshwor",
    address: "Shantinagar Marga, Ward 31, Kathmandu",
    nearbyLandmark: "3 min walk from Everest Hospital",
    roomType: "Single Room",
    monthlyRent: 9500,
    deposit: 9500,
    estimatedUtilities: 1200,
    waterSupply: "24/7",
    parking: "Bike",
    furnished: true,
    wifiAvailable: true,
    attachedBathroom: false,
    kitchenAvailable: true,
    description: "Bright east-facing single room on the second floor with steady 24/7 boring water, fiber Wi-Fi, study desk, and shared rooftop kitchen access.",
    imageUrl: "https://images.unsplash.com/photo-1522771739844-6a9f6d5f14af?w=800",
    status: "approved",
    ts: BASE_TIME,
  }),
  buildRoom({
    id: "kf_demo_room_02",
    ownerId: "kf_demo_owner_01",
    title: "TU Student Single Room in Balkhu",
    area: "Balkhu",
    address: "Kuleshwor Height Marg, Ward 14, Kathmandu",
    nearbyLandmark: "5 min walk from Tribhuvan University Gate",
    roomType: "Single Room",
    monthlyRent: 7500,
    deposit: 5000,
    estimatedUtilities: 900,
    waterSupply: "Scheduled",
    parking: "None",
    furnished: false,
    wifiAvailable: true,
    attachedBathroom: false,
    kitchenAvailable: true,
    description: "Quiet ground-floor room ideal for university students, featuring tiled flooring, dedicated kitchen slab, and morning water supply.",
    imageUrl: "https://images.unsplash.com/photo-1505693416388-ac5ce068fe85?w=800",
    status: "approved",
    ts: BASE_TIME + 1 * DAY,
  }),
  buildRoom({
    id: "kf_demo_room_03",
    ownerId: "kf_demo_owner_01",
    title: "Executive Furnished Flat in Maitidevi",
    area: "Maitidevi",
    address: "Maitidevi Temple Road, Ward 30, Kathmandu",
    nearbyLandmark: "4 min walk from Maitidevi Chowk",
    roomType: "Flat",
    monthlyRent: 32000,
    deposit: 32000,
    estimatedUtilities: 2800,
    waterSupply: "24/7",
    parking: "Bike & Car",
    furnished: true,
    wifiAvailable: true,
    attachedBathroom: true,
    kitchenAvailable: true,
    description: "Full-floor furnished flat featuring modular kitchen, washing machine, solar hot water, private veranda, and covered parking.",
    imageUrl: "https://images.unsplash.com/photo-1493809842364-78817add7ffb?w=800",
    status: "approved",
    ts: BASE_TIME + 2 * DAY,
  }),
  buildRoom({
    id: "kf_demo_room_04",
    ownerId: "kf_demo_owner_01",
    title: "Modern 1BHK near Shankhamul Park",
    area: "New Baneshwor",
    address: "Shankhamul Lane 4, Ward 10, Kathmandu",
    nearbyLandmark: "2 min walk from Shankhamul Bridge",
    roomType: "1BHK",
    monthlyRent: 19500,
    deposit: 19500,
    estimatedUtilities: 1800,
    waterSupply: "24/7",
    parking: "Bike",
    furnished: true,
    wifiAvailable: true,
    attachedBathroom: true,
    kitchenAvailable: true,
    description: "Newly painted 1BHK suite with sunny living area, granite kitchen counter, inverter backup, and gated two-wheeler parking.",
    imageUrl: "https://images.unsplash.com/photo-1505691938895-1758d7feb511?w=800",
    status: "pending",
    ts: BASE_TIME + 3 * DAY,
  }),
  buildRoom({
    id: "kf_demo_room_05",
    ownerId: "kf_demo_owner_02",
    title: "Quiet 1BHK Apartment near Patan Durbar",
    area: "Lalitpur (Patan)",
    address: "Mangal Bazar Road, Ward 11, Lalitpur",
    nearbyLandmark: "4 min walk from Pulchowk Engineering Campus",
    roomType: "1BHK",
    monthlyRent: 18000,
    deposit: 18000,
    estimatedUtilities: 1800,
    waterSupply: "24/7",
    parking: "Bike & Car",
    furnished: true,
    wifiAvailable: true,
    attachedBathroom: true,
    kitchenAvailable: true,
    description: "Well-ventilated 1BHK unit with separate living room, modular kitchen counter, hot water geyser, and secure compound parking.",
    imageUrl: "https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?w=800",
    status: "approved",
    ts: BASE_TIME + 4 * DAY,
  }),
  buildRoom({
    id: "kf_demo_room_06",
    ownerId: "kf_demo_owner_02",
    title: "Family 2BHK Apartment in Satdobato",
    area: "Satdobato",
    address: "Ring Road Inner Galli, Ward 15, Lalitpur",
    nearbyLandmark: "3 min walk from Satdobato Swimming Complex",
    roomType: "2BHK",
    monthlyRent: 25000,
    deposit: 25000,
    estimatedUtilities: 2200,
    waterSupply: "24/7",
    parking: "Bike & Car",
    furnished: false,
    wifiAvailable: true,
    attachedBathroom: true,
    kitchenAvailable: true,
    description: "Spacious second-floor 2BHK flat with wide balcony, parquet bedrooms, RO drinking water line, and dedicated parking.",
    imageUrl: "https://images.unsplash.com/photo-1554995207-c18c203602cb?w=800",
    status: "approved",
    ts: BASE_TIME + 5 * DAY,
  }),
  buildRoom({
    id: "kf_demo_room_07",
    ownerId: "kf_demo_owner_02",
    title: "Boutique Furnished Flat in Thamel",
    area: "Thamel",
    address: "Paknajol Height, Ward 16, Kathmandu",
    nearbyLandmark: "5 min walk from Garden of Dreams",
    roomType: "Flat",
    monthlyRent: 38000,
    deposit: 38000,
    estimatedUtilities: 3200,
    waterSupply: "24/7",
    parking: "Bike",
    furnished: true,
    wifiAvailable: true,
    attachedBathroom: true,
    kitchenAvailable: true,
    description: "Quiet courtyard flat in Paknajol with full furniture, induction stove, hot shower, workspace corner, and 24-hour security.",
    imageUrl: "https://images.unsplash.com/photo-1536376072261-38c75010e6c9?w=800",
    status: "approved",
    ts: BASE_TIME + 6 * DAY,
  }),
  buildRoom({
    id: "kf_demo_room_08",
    ownerId: "kf_demo_owner_02",
    title: "Cozy Rooftop Room at Jhamsikhel",
    area: "Lalitpur (Patan)",
    address: "Jhamsikhel Tole, Ward 3, Lalitpur",
    nearbyLandmark: "2 min walk from British School Lane",
    roomType: "Single Room",
    monthlyRent: 10500,
    deposit: 10500,
    estimatedUtilities: 1000,
    waterSupply: "24/7",
    parking: "Bike",
    furnished: true,
    wifiAvailable: true,
    attachedBathroom: true,
    kitchenAvailable: false,
    description: "Top-floor private room with terrace access, attached bathroom, single bed, wardrobe, and high-speed fiber internet.",
    imageUrl: "https://images.unsplash.com/photo-1499955085172-a104c9463ece?w=800",
    status: "pending",
    ts: BASE_TIME + 7 * DAY,
  }),
  buildRoom({
    id: "kf_demo_room_09",
    ownerId: "kf_demo_owner_03",
    title: "Budget Twin Sharing Room at Koteshwor",
    area: "Koteshwor",
    address: "Jadibuti Chowk Lane, Ward 32, Kathmandu",
    nearbyLandmark: "2 min walk from Koteshwor Ring Road Stop",
    roomType: "Shared Room",
    monthlyRent: 5500,
    deposit: 5500,
    estimatedUtilities: 800,
    waterSupply: "Scheduled",
    parking: "Bike",
    furnished: true,
    wifiAvailable: true,
    attachedBathroom: false,
    kitchenAvailable: false,
    description: "Clean twin-sharing student room with two study desks, wardrobes, fiber Wi-Fi, and quick Ring Road bus connectivity.",
    imageUrl: "https://images.unsplash.com/photo-1540518614846-7eded433c457?w=800",
    status: "approved",
    ts: BASE_TIME + 8 * DAY,
  }),
  buildRoom({
    id: "kf_demo_room_10",
    ownerId: "kf_demo_owner_03",
    title: "Central 1BHK near Putalisadak IT Hub",
    area: "Putalisadak",
    address: "Dillibazar Link Road, Ward 28, Kathmandu",
    nearbyLandmark: "2 min walk from Padmodaya Mode",
    roomType: "1BHK",
    monthlyRent: 16500,
    deposit: 16500,
    estimatedUtilities: 1500,
    waterSupply: "Scheduled",
    parking: "Bike",
    furnished: true,
    wifiAvailable: true,
    attachedBathroom: true,
    kitchenAvailable: true,
    description: "Semi-furnished 1BHK close to IT offices and colleges, equipped with inverter backup and locked courtyard bike parking.",
    imageUrl: "https://images.unsplash.com/photo-1484154218962-a197022b5858?w=800",
    status: "approved",
    ts: BASE_TIME + 9 * DAY,
  }),
  buildRoom({
    id: "kf_demo_room_11",
    ownerId: "kf_demo_owner_03",
    title: "Single Room near Kalanki Chowk",
    area: "Kalanki",
    address: "Syuchatar Road, Ward 14, Kathmandu",
    nearbyLandmark: "4 min walk from Kalanki Overhead Bridge",
    roomType: "Single Room",
    monthlyRent: 8000,
    deposit: 8000,
    estimatedUtilities: 950,
    waterSupply: "Scheduled",
    parking: "Bike",
    furnished: false,
    wifiAvailable: true,
    attachedBathroom: false,
    kitchenAvailable: true,
    description: "Freshly tiled single room with good daylight, separate electric sub-meter, shared terrace, and convenient highway bus stop access.",
    imageUrl: "https://images.unsplash.com/photo-1513694203232-719a280e022f?w=800",
    status: "pending",
    ts: BASE_TIME + 10 * DAY,
  }),
  buildRoom({
    id: "kf_demo_room_12",
    ownerId: "kf_demo_owner_03",
    title: "Shared Student Room at Tinkune",
    area: "Koteshwor",
    address: "Tinkune Side Lane, Kathmandu",
    nearbyLandmark: "3 min walk from Tinkune Park",
    roomType: "Shared Room",
    monthlyRent: 6200,
    deposit: 6200,
    estimatedUtilities: 850,
    waterSupply: "Tanker/Limited",
    parking: "None",
    furnished: true,
    wifiAvailable: true,
    attachedBathroom: false,
    kitchenAvailable: false,
    description: "Double-bed shared room suitable for internship students near Tinkune.",
    imageUrl: "https://images.unsplash.com/photo-1524758631624-e2822e304c36?w=800",
    status: "rejected",
    adminNote: "Incomplete street address and missing water supply details.",
    ts: BASE_TIME + 11 * DAY,
  }),
  buildRoom({
    id: "kf_demo_room_13",
    ownerId: "kf_demo_owner_04",
    title: "Spacious 2BHK Family Flat at Chabahil",
    area: "Chabahil",
    address: "Gopikrishna Nagar, Ward 7, Kathmandu",
    nearbyLandmark: "3 min walk from Chabahil Chowk",
    roomType: "2BHK",
    monthlyRent: 24000,
    deposit: 24000,
    estimatedUtilities: 2200,
    waterSupply: "24/7",
    parking: "Bike",
    furnished: false,
    wifiAvailable: true,
    attachedBathroom: true,
    kitchenAvailable: true,
    description: "Bright third-floor 2BHK flat with south-facing balcony, separate dining corner, attached master bathroom, and filtered water.",
    imageUrl: "https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?w=800",
    status: "approved",
    ts: BASE_TIME + 12 * DAY,
  }),
  buildRoom({
    id: "kf_demo_room_14",
    ownerId: "kf_demo_owner_04",
    title: "Serene 2BHK Apartment near Boudha Stupa",
    area: "Boudha",
    address: "Tusal Marg, Ward 6, Kathmandu",
    nearbyLandmark: "6 min walk from Boudhanath Stupa Gate",
    roomType: "2BHK",
    monthlyRent: 28000,
    deposit: 28000,
    estimatedUtilities: 2000,
    waterSupply: "24/7",
    parking: "Car",
    furnished: true,
    wifiAvailable: true,
    attachedBathroom: true,
    kitchenAvailable: true,
    description: "Quiet residential 2BHK apartment with abundant natural sunlight, wooden flooring, terrace views, and gated car parking.",
    imageUrl: "https://images.unsplash.com/photo-1512918728675-ed5a9ecdebfd?w=800",
    status: "approved",
    ts: BASE_TIME + 13 * DAY,
  }),
  buildRoom({
    id: "kf_demo_room_15",
    ownerId: "kf_demo_owner_04",
    title: "Diplomatic Enclave Flat in Lazimpat",
    area: "Lazimpat",
    address: "Lazimpat Road Lane 2, Ward 2, Kathmandu",
    nearbyLandmark: "3 min walk from Radisson Hotel",
    roomType: "Flat",
    monthlyRent: 42000,
    deposit: 42000,
    estimatedUtilities: 3500,
    waterSupply: "24/7",
    parking: "Bike & Car",
    furnished: true,
    wifiAvailable: true,
    attachedBathroom: true,
    kitchenAvailable: true,
    description: "Premium furnished residence featuring full modular kitchen, AC split unit, solar geyser, laundry balcony, and security guard.",
    imageUrl: "https://images.unsplash.com/photo-1600210492486-724fe5c67fb0?w=800",
    status: "pending",
    ts: BASE_TIME + 14 * DAY,
  }),
  buildRoom({
    id: "kf_demo_room_16",
    ownerId: "kf_demo_owner_04",
    title: "1BHK Corner Unit at Panipokhari",
    area: "Maharajgunj",
    address: "Panipokhari Height, Ward 3, Kathmandu",
    nearbyLandmark: "4 min walk from Teaching Hospital South Gate",
    roomType: "1BHK",
    monthlyRent: 21000,
    deposit: 21000,
    estimatedUtilities: 1900,
    waterSupply: "24/7",
    parking: "Bike",
    furnished: true,
    wifiAvailable: true,
    attachedBathroom: true,
    kitchenAvailable: true,
    description: "Corner 1BHK apartment ideal for medical residents and professionals near Panipokhari.",
    imageUrl: "https://images.unsplash.com/photo-1586023492125-27b2c045efd7?w=800",
    status: "rejected",
    adminNote: "Please upload clearer interior photos showing the bathroom and kitchen.",
    ts: BASE_TIME + 15 * DAY,
  }),
  buildRoom({
    id: "kf_demo_room_17",
    ownerId: "kf_demo_owner_05",
    title: "Bright 1BHK near Teaching Hospital",
    area: "Maharajgunj",
    address: "Chakrapath Narayan Gopal Marg, Ward 3, Kathmandu",
    nearbyLandmark: "3 min walk from TU Teaching Hospital",
    roomType: "1BHK",
    monthlyRent: 20000,
    deposit: 20000,
    estimatedUtilities: 1700,
    waterSupply: "24/7",
    parking: "Bike",
    furnished: true,
    wifiAvailable: true,
    attachedBathroom: true,
    kitchenAvailable: true,
    description: "Quiet first-floor 1BHK apartment with sunny bedroom, hot water, backup power, and covered bike parking.",
    imageUrl: "https://images.unsplash.com/photo-1595526114035-0d45ed16cfbf?w=800",
    status: "approved",
    ts: BASE_TIME + 16 * DAY,
  }),
  buildRoom({
    id: "kf_demo_room_18",
    ownerId: "kf_demo_owner_05",
    title: "Garden-View 2BHK Flat in Suryabinayak",
    area: "Bhaktapur",
    address: "Suryabinayak Chowk Road, Ward 6, Bhaktapur",
    nearbyLandmark: "5 min walk from Suryabinayak Araniko Stop",
    roomType: "2BHK",
    monthlyRent: 22000,
    deposit: 22000,
    estimatedUtilities: 1600,
    waterSupply: "24/7",
    parking: "Bike & Car",
    furnished: false,
    wifiAvailable: true,
    attachedBathroom: true,
    kitchenAvailable: true,
    description: "Calm 2BHK flat with mountain terrace views, spacious kitchen, underground reserve tank, and compound car parking.",
    imageUrl: "https://images.unsplash.com/photo-1616594039964-ae9021a400a0?w=800",
    status: "approved",
    ts: BASE_TIME + 17 * DAY,
  }),
  buildRoom({
    id: "kf_demo_room_19",
    ownerId: "kf_demo_owner_05",
    title: "Clean Single Room near Sallaghari",
    area: "Bhaktapur",
    address: "Sallaghari Nikoshera Road, Ward 1, Bhaktapur",
    nearbyLandmark: "4 min walk from Sallaghari Pine Forest",
    roomType: "Single Room",
    monthlyRent: 7000,
    deposit: 7000,
    estimatedUtilities: 750,
    waterSupply: "Scheduled",
    parking: "Bike",
    furnished: false,
    wifiAvailable: true,
    attachedBathroom: false,
    kitchenAvailable: true,
    description: "Affordable sunny single room near Khwopa and Sallaghari bus route with private kitchen corner and bike parking.",
    imageUrl: "https://images.unsplash.com/photo-1618221195710-dd6b41faaea6?w=800",
    status: "pending",
    ts: BASE_TIME + 18 * DAY,
  }),
  buildRoom({
    id: "kf_demo_room_20",
    ownerId: "kf_demo_owner_05",
    title: "2BHK Floor near Rabi Bhawan",
    area: "Kalanki",
    address: "Rabi Bhawan Ring Road, Ward 13, Kathmandu",
    nearbyLandmark: "3 min walk from Lincoln College",
    roomType: "2BHK",
    monthlyRent: 23500,
    deposit: 23500,
    estimatedUtilities: 2100,
    waterSupply: "Scheduled",
    parking: "Bike",
    furnished: false,
    wifiAvailable: true,
    attachedBathroom: true,
    kitchenAvailable: true,
    description: "Second-floor 2BHK residential unit close to Rabi Bhawan chowk.",
    imageUrl: "https://images.unsplash.com/photo-1600585154340-be6161a56a0c?w=800",
    status: "rejected",
    adminNote: "Deposit and utility breakdown must match the property description.",
    ts: BASE_TIME + 19 * DAY,
  }),
];

const ROOMS_BY_ID = Object.fromEntries(DEMO_ROOMS.map((r) => [r.id, r]));

const DEMO_SAVED_ROOMS = {
  kf_demo_seeker_01: ["kf_demo_room_01", "kf_demo_room_05", "kf_demo_room_10", "kf_demo_room_14"],
  kf_demo_seeker_02: ["kf_demo_room_02", "kf_demo_room_09", "kf_demo_room_18"],
  kf_demo_seeker_03: ["kf_demo_room_03", "kf_demo_room_06", "kf_demo_room_07", "kf_demo_room_13", "kf_demo_room_17"],
};

function buildInquiry(spec) {
  const room = ROOMS_BY_ID[spec.roomId];
  const seeker = OWNERS_BY_ID[spec.seekerId];
  const owner = OWNERS_BY_ID[room.ownerId];
  return {
    id: spec.id,
    roomId: room.id,
    roomTitle: room.title,
    roomArea: room.area,
    monthlyRent: room.monthlyRent,
    seekerId: seeker.id,
    seekerName: seeker.name,
    seekerEmail: seeker.email,
    seekerPhone: seeker.phone,
    ownerId: owner.id,
    ownerName: owner.name,
    ownerPhone: owner.phone,
    message: spec.message,
    preferredVisitDate: spec.preferredVisitDate,
    status: spec.status,
    ownerReply: spec.ownerReply || "",
    createdAt: spec.createdAt,
  };
}

const DEMO_INQUIRIES = [
  buildInquiry({
    id: "kf_demo_inquiry_01",
    roomId: "kf_demo_room_01",
    seekerId: "kf_demo_seeker_01",
    message: "Hi, is this single room available for viewing this Saturday at 10 AM?",
    preferredVisitDate: "2026-12-26",
    status: "pending",
    createdAt: BASE_TIME + 20 * DAY,
  }),
  buildInquiry({
    id: "kf_demo_inquiry_02",
    roomId: "kf_demo_room_05",
    seekerId: "kf_demo_seeker_01",
    message: "Hello, I work nearby in Pulchowk and would like to inspect the 1BHK tomorrow evening.",
    preferredVisitDate: "2026-12-22",
    status: "accepted",
    ownerReply: "Sure, please come at 5:30 PM. Call me when you reach Mangal Bazar.",
    createdAt: BASE_TIME + 18 * DAY,
  }),
  buildInquiry({
    id: "kf_demo_inquiry_03",
    roomId: "kf_demo_room_10",
    seekerId: "kf_demo_seeker_01",
    message: "Does the building have inverter backup for desktop computers during short power cuts?",
    preferredVisitDate: "2026-12-24",
    status: "accepted",
    ownerReply: "Yes, inverter backup covers lights and Wi-Fi sockets. Visit confirmed for Thursday 2 PM.",
    createdAt: BASE_TIME + 17 * DAY,
  }),
  buildInquiry({
    id: "kf_demo_inquiry_04",
    roomId: "kf_demo_room_14",
    seekerId: "kf_demo_seeker_01",
    message: "Interested in a 12-month lease for two people. Can we visit Sunday morning?",
    preferredVisitDate: "2026-12-27",
    status: "declined",
    ownerReply: "Sorry, another family has already scheduled a final walkthrough for Sunday morning.",
    createdAt: BASE_TIME + 16 * DAY,
  }),
  buildInquiry({
    id: "kf_demo_inquiry_05",
    roomId: "kf_demo_room_02",
    seekerId: "kf_demo_seeker_02",
    message: "I am a TU MSc student looking to move in on the 1st of Magh. Is morning viewing okay?",
    preferredVisitDate: "2026-12-25",
    status: "pending",
    createdAt: BASE_TIME + 20 * DAY + 3_600_000,
  }),
  buildInquiry({
    id: "kf_demo_inquiry_06",
    roomId: "kf_demo_room_09",
    seekerId: "kf_demo_seeker_02",
    message: "Hi, is the other bed in the shared room occupied by a female student?",
    preferredVisitDate: "2026-12-23",
    status: "accepted",
    ownerReply: "Yes, another student stays there. Happy to show the room at 4 PM on Wednesday.",
    createdAt: BASE_TIME + 19 * DAY,
  }),
  buildInquiry({
    id: "kf_demo_inquiry_07",
    roomId: "kf_demo_room_18",
    seekerId: "kf_demo_seeker_02",
    message: "Can we park one car and one scooter inside the gate?",
    preferredVisitDate: "2026-12-28",
    status: "accepted",
    ownerReply: "Yes, both fit comfortably in the compound. See you Sunday at 11 AM.",
    createdAt: BASE_TIME + 15 * DAY,
  }),
  buildInquiry({
    id: "kf_demo_inquiry_08",
    roomId: "kf_demo_room_03",
    seekerId: "kf_demo_seeker_03",
    message: "Looking for a quiet long-term flat near Maitidevi. Is Friday afternoon possible for a visit?",
    preferredVisitDate: "2026-12-26",
    status: "accepted",
    ownerReply: "Friday at 3 PM works well. Text me 15 minutes before arriving.",
    createdAt: BASE_TIME + 18 * DAY + 7_200_000,
  }),
  buildInquiry({
    id: "kf_demo_inquiry_09",
    roomId: "kf_demo_room_06",
    seekerId: "kf_demo_seeker_03",
    message: "Hello, are pets allowed in the Satdobato 2BHK apartment?",
    preferredVisitDate: "2026-12-27",
    status: "declined",
    ownerReply: "Unfortunately society rules on that floor do not allow pets.",
    createdAt: BASE_TIME + 17 * DAY + 5_400_000,
  }),
  buildInquiry({
    id: "kf_demo_inquiry_10",
    roomId: "kf_demo_room_07",
    seekerId: "kf_demo_seeker_03",
    message: "Is Wi-Fi included in the monthly utilities estimate for the Thamel flat?",
    preferredVisitDate: "2026-12-29",
    status: "pending",
    createdAt: BASE_TIME + 21 * DAY,
  }),
];

function initAdmin() {
  if (admin.apps.length) return;
  const usingEmulator =
    Boolean(process.env.FIREBASE_AUTH_EMULATOR_HOST) ||
    Boolean(process.env.FIREBASE_DATABASE_EMULATOR_HOST);

  if (usingEmulator) {
    admin.initializeApp({
      projectId: PROJECT_ID,
      databaseURL: DATABASE_URL,
    });
    return;
  }

  const credPath = process.env.GOOGLE_APPLICATION_CREDENTIALS;
  if (!credPath || !fs.existsSync(credPath)) {
    console.error(
      "Missing credentials. Set GOOGLE_APPLICATION_CREDENTIALS to a service account JSON outside the repository, or start Firebase Auth/RTDB emulators."
    );
    process.exit(1);
  }

  const serviceAccount = JSON.parse(fs.readFileSync(credPath, "utf8"));
  admin.initializeApp({
    credential: admin.credential.cert(serviceAccount),
    databaseURL: DATABASE_URL,
  });
}

async function upsertAuthUser(user) {
  const auth = admin.auth();
  try {
    await auth.getUser(user.id);
    await auth.updateUser(user.id, {
      email: user.email,
      password: user.password,
      displayName: user.name,
      emailVerified: true,
    });
    return "updated";
  } catch (err) {
    if (err.code !== "auth/user-not-found") throw err;
  }

  try {
    const existingByEmail = await auth.getUserByEmail(user.email);
    await auth.deleteUser(existingByEmail.uid);
  } catch (err) {
    if (err.code !== "auth/user-not-found") throw err;
  }

  await auth.createUser({
    uid: user.id,
    email: user.email,
    password: user.password,
    displayName: user.name,
    emailVerified: true,
  });
  return "created";
}

async function seedAll() {
  initAdmin();
  const db = admin.database();
  let createdCount = 0;
  let updatedCount = 0;

  for (const user of DEMO_USERS) {
    const status = await upsertAuthUser(user);
    if (status === "created") createdCount++;
    else updatedCount++;
  }

  const updates = {};
  for (const u of DEMO_USERS) {
    updates[`users/${u.id}`] = {
      id: u.id,
      name: u.name,
      email: u.email,
      phone: u.phone,
      role: u.role,
      isVerified: u.isVerified,
      createdAt: u.createdAt,
    };
  }
  for (const r of DEMO_ROOMS) {
    updates[`rooms/${r.id}`] = r;
  }
  let savedCount = 0;
  for (const [seekerId, roomIds] of Object.entries(DEMO_SAVED_ROOMS)) {
    roomIds.forEach((roomId, idx) => {
      updates[`saved_rooms/${seekerId}/${roomId}`] = {
        roomId,
        userId: seekerId,
        savedAt: BASE_TIME + (20 + idx) * DAY,
      };
      savedCount++;
    });
  }
  for (const inq of DEMO_INQUIRIES) {
    updates[`inquiries/${inq.id}`] = inq;
  }

  await db.ref().update(updates);

  const approved = DEMO_ROOMS.filter((r) => r.status === "approved").length;
  const pending = DEMO_ROOMS.filter((r) => r.status === "pending").length;
  const rejected = DEMO_ROOMS.filter((r) => r.status === "rejected").length;
  console.log(
    `Seeded ${DEMO_USERS.length} Auth users (${createdCount} created, ${updatedCount} updated), ${DEMO_ROOMS.length} rooms (${approved} approved, ${pending} pending, ${rejected} rejected), ${savedCount} saved_rooms, ${DEMO_INQUIRIES.length} inquiries.`
  );
}

async function resetDemoOnly() {
  initAdmin();
  const auth = admin.auth();
  const db = admin.database();
  let deletedAuth = 0;

  for (const u of DEMO_USERS) {
    try {
      await auth.deleteUser(u.id);
      deletedAuth++;
    } catch (err) {
      if (err.code !== "auth/user-not-found") throw err;
    }
  }

  const removals = {};
  for (const u of DEMO_USERS) {
    removals[`users/${u.id}`] = null;
    removals[`saved_rooms/${u.id}`] = null;
  }
  for (const r of DEMO_ROOMS) {
    removals[`rooms/${r.id}`] = null;
  }
  for (const inq of DEMO_INQUIRIES) {
    removals[`inquiries/${inq.id}`] = null;
  }
  await db.ref().update(removals);

  console.log(
    `Reset demo records only: removed ${deletedAuth} demo Auth accounts and ${Object.keys(removals).length} kf_demo_* RTDB paths.`
  );
}

const isReset = process.argv.includes("--reset");
(isReset ? resetDemoOnly() : seedAll())
  .then(() => process.exit(0))
  .catch((err) => {
    console.error("Seed error:", err);
    process.exit(1);
  });
