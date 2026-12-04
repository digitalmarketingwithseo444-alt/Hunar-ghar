export const PAKISTAN_CITIES = [
  'Lahore',
  'Karachi',
  'Islamabad',
  'Rawalpindi',
  'Faisalabad',
  'Multan',
  'Peshawar',
  'Quetta',
  'Sialkot',
  'Gujranwala',
  'Hyderabad',
  'Bahawalpur',
];

export const CATEGORIES = [
  { id: 'clothing_stitching', nameEn: 'Clothing & Stitching', nameUr: 'کپڑے اور سلائی', isService: false },
  { id: 'handmade_crafts', nameEn: 'Handmade Crafts', nameUr: 'دستکاری', isService: false },
  { id: 'embroidery_crochet', nameEn: 'Embroidery & Crochet', nameUr: 'کڑھائی اور قریشیہ', isService: false },
  { id: 'homemade_food', nameEn: 'Homemade Food', nameUr: 'گھریلو کھانے', isService: false },
  { id: 'baking_cakes', nameEn: 'Baking & Cakes', nameUr: 'بیکنگ اور کیک', isService: false },
  { id: 'jewellery_making', nameEn: 'Jewellery Making', nameUr: 'جیولری سازی', isService: false },
  { id: 'beauty_makeup', nameEn: 'Beauty & Makeup', nameUr: 'بیوٹی اور میک اپ', isService: true },
  { id: 'mehndi_services', nameEn: 'Mehndi Services', nameUr: 'مہندی سروسز', isService: true },
  { id: 'home_decoration', nameEn: 'Home Decoration', nameUr: 'گھر کی سجاوٹ', isService: false },
  { id: 'art_painting', nameEn: 'Art & Painting', nameUr: 'آرٹ اور پینٹنگ', isService: false },
  { id: 'tutoring_education', nameEn: 'Tutoring & Education', nameUr: 'ٹیوشن اور تعلیم', isService: true },
  { id: 'graphic_designing', nameEn: 'Graphic Designing', nameUr: 'گرافک ڈیزائننگ', isService: true },
  { id: 'digital_marketing', nameEn: 'Digital Marketing', nameUr: 'ڈیجیٹل مارکیٹنگ', isService: true },
  { id: 'freelancing_services', nameEn: 'Freelancing Services', nameUr: 'فری لانسنگ سروسز', isService: true },
  { id: 'other_home_skills', nameEn: 'Other Home Skills', nameUr: 'دیگر گھریلو ہنر', isService: true },
];

export const BUSINESS_TIPS = [
  {
    id: 'pricing',
    category: 'Pricing',
    titleEn: 'How to Price Handmade Crafts in PKR',
    titleUr: 'پاکستانی روپے میں دستکاری کی قیمت کیسے طے کریں',
    summaryEn: 'Calculate materials, time, packaging, and fair profit margins.',
    summaryUr: 'میٹریل، وقت، پیکجنگ اور مناسب منافع کا حساب لگائیں۔',
    bodyEn:
      'Add material cost + packaging + estimated hours × hourly rate, then add a 20–30% growth margin so your home business stays sustainable.',
  },
  {
    id: 'photos',
    category: 'Photography',
    titleEn: 'Take Bright Photos Near a Window',
    titleUr: 'کھڑکی کے پاس قدرتی روشنی میں تصاویر لیں',
    summaryEn: 'Clear natural daylight photos earn 3x more enquiries.',
    summaryUr: 'قدرتی روشنی میں لی گئی تصاویر زیادہ کسٹمرز لاتی ہیں۔',
    bodyEn:
      'Place your handmade product on a clean cotton cloth or wooden table beside a sunlit window. Avoid harsh overhead flash and show close-up details.',
  },
  {
    id: 'whatsapp',
    category: 'Marketing',
    titleEn: 'Respond Fast & Professionally on WhatsApp',
    titleUr: 'واٹس ایپ پر فوری اور پیشہ ورانہ جواب دیں',
    summaryEn: 'Turn enquiries into confirmed custom orders across Pakistan.',
    summaryUr: 'کسٹمر کے پیغامات کو مستقل آرڈرز میں بدلیں۔',
    bodyEn:
      'Share clear delivery timelines (e.g., 3–5 working days via TCS/Leopard), transparent courier charges, and confirmation photos before dispatch.',
  },
];

export const INITIAL_LISTINGS = [
  {
    id: 'hg-1',
    title: 'Hand-Embroidered Phulkari Shawl',
    description:
      'Authentic Bahawalpur-style cotton silk shawl with dense handmade silk thread embroidery. Custom color borders available on order.',
    categoryId: 'embroidery_crochet',
    pricePkr: 4800,
    city: 'Multan',
    sellerName: 'Ayesha Craft Studio',
    whatsapp: '+923001112233',
    deliveryInfo: 'Nationwide COD in 3–5 days',
    availability: 'Available',
    moderationStatus: 'approved',
    views: 142,
    image: '/images/craft.jpg',
    reviews: [
      { id: 'r1', author: 'Sana Tariq', rating: 5, comment: 'Finest handwork and neat finishing!' },
    ],
  },
  {
    id: 'hg-2',
    title: 'Custom Bridal & Party Suit Stitching',
    description:
      'Neat ladies boutique-quality tailoring from home with lace detailing, trouser finishing, and timely fitting across Gulberg & DHA.',
    categoryId: 'clothing_stitching',
    pricePkr: 3200,
    city: 'Lahore',
    sellerName: 'Zainab Boutique Home',
    whatsapp: '+923214445566',
    deliveryInfo: 'Pickup & Rider Delivery in Lahore',
    availability: 'Available',
    moderationStatus: 'approved',
    views: 118,
    image: '/images/hero.jpg',
    reviews: [],
  },
  {
    id: 'hg-3',
    title: 'Homemade Chicken & Vegetable Frozen Samosas (24 pcs)',
    description:
      'Hygienically prepared in a clean home kitchen using pure spices and fresh chicken breast. Ready to fry for tea time or Iftar.',
    categoryId: 'homemade_food',
    pricePkr: 1450,
    city: 'Karachi',
    sellerName: 'Amna Home Kitchen',
    whatsapp: '+923337778899',
    deliveryInfo: 'Same-day delivery in Karachi',
    availability: 'Available',
    moderationStatus: 'approved',
    views: 205,
    image: '/images/craft.jpg',
    reviews: [
      { id: 'r2', author: 'Hira Mansoor', rating: 5, comment: 'Crispy, fresh, and super hygienic!' },
    ],
  },
  {
    id: 'hg-4',
    title: 'Online Quran, Urdu & O-Level Math Tuition',
    description:
      'Experienced female home educator offering 1-on-1 live online classes for kids and girls with weekly parent progress updates.',
    categoryId: 'tutoring_education',
    pricePkr: 6000,
    city: 'Islamabad',
    sellerName: 'Ustada Fatima Academy',
    whatsapp: '+923451122334',
    deliveryInfo: 'Online Zoom / Google Meet',
    availability: 'Available',
    moderationStatus: 'approved',
    views: 94,
    image: '/images/hero.jpg',
    reviews: [],
  },
];

export function formatPkr(amount) {
  return `PKR ${Number(amount || 0).toLocaleString('en-US')}`;
}
