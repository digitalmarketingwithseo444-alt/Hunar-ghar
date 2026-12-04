import React, { useEffect, useMemo, useState } from 'react';
import {
  CheckCircle,
  Heart,
  Languages,
  Lightbulb,
  Mail,
  MapPin,
  MessageCircle,
  Plus,
  Search,
  ShieldCheck,
  ShoppingBag,
  Star,
  Store,
  Trash2,
  X,
} from 'lucide-react';
import {
  BUSINESS_TIPS,
  CATEGORIES,
  INITIAL_LISTINGS,
  PAKISTAN_CITIES,
  formatPkr,
} from './data/marketplaceData.js';

const STORAGE_KEY = 'hunarghar_web_state_v1';

function loadSavedState() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return null;
    return JSON.parse(raw);
  } catch {
    return null;
  }
}

export default function App() {
  const saved = useMemo(() => loadSavedState(), []);

  const [lang, setLang] = useState(saved?.lang || 'en');
  const [roleMode, setRoleMode] = useState('customer'); // customer | seller | admin
  const [customerTab, setCustomerTab] = useState('discover'); // discover | favorites | enquiries | tips
  const [sellerTab, setSellerTab] = useState('dashboard'); // dashboard | add | enquiries | profile | tips

  const [listings, setListings] = useState(saved?.listings || INITIAL_LISTINGS);
  const [favorites, setFavorites] = useState(saved?.favorites || []);
  const [enquiries, setEnquiries] = useState(
    saved?.enquiries || [
      {
        id: 'enq-1',
        productId: 'hg-1',
        productTitle: 'Hand-Embroidered Phulkari Shawl',
        customerName: 'Nadia Hassan',
        customerPhone: '+923015556677',
        message: 'Assalam-o-Alaikum, can you customize this shawl in emerald green with gold border?',
        status: 'Unread',
        createdAt: 'Today',
      },
    ],
  );
  const [sellerProfile, setSellerProfile] = useState(
    saved?.sellerProfile || {
      fullName: 'Fatima Noor',
      businessName: 'Noor Home Artisans',
      city: 'Lahore',
      area: 'Johar Town',
      bio: 'Creating handmade embroidery, custom home decor, and bespoke stitching from home.',
      whatsapp: '+923001234567',
      availability: 'Mon – Sat, 10 AM – 6 PM',
    },
  );

  // Filters & modals
  const [query, setQuery] = useState('');
  const [selectedCategory, setSelectedCategory] = useState('all');
  const [selectedCity, setSelectedCity] = useState('all');
  const [sortBy, setSortBy] = useState('newest');
  const [activeProduct, setActiveProduct] = useState(null);
  const [enquiryForm, setEnquiryForm] = useState({ name: '', phone: '+92', message: '' });
  const [reviewForm, setReviewForm] = useState({ author: '', rating: 5, comment: '' });
  const [toast, setToast] = useState('');

  // Seller add product state
  const [newProduct, setNewProduct] = useState({
    title: '',
    description: '',
    categoryId: CATEGORIES[0].id,
    pricePkr: '',
    city: 'Lahore',
    deliveryInfo: 'Cash on Delivery / Courier available',
    image: '/images/craft.jpg',
  });

  useEffect(() => {
    try {
      localStorage.setItem(
        STORAGE_KEY,
        JSON.stringify({ lang, listings, favorites, enquiries, sellerProfile }),
      );
    } catch {
      // Ignore quota errors
    }
  }, [lang, listings, favorites, enquiries, sellerProfile]);

  useEffect(() => {
    document.documentElement.dir = lang === 'ur' ? 'rtl' : 'ltr';
    document.documentElement.lang = lang === 'ur' ? 'ur' : 'en';
  }, [lang]);

  const showToast = (msg) => {
    setToast(msg);
    setTimeout(() => setToast(''), 2800);
  };

  const isUrdu = lang === 'ur';

  const t = {
    tagline: isUrdu ? 'آپ کا ہنر، آپ کا گھر، آپ کی کمائی' : 'Your Skills, Your Home, Your Earnings.',
    heroTitle: isUrdu
      ? 'ہنرمند خواتین کا ساتھ دیں — مقامی خریدیں'
      : 'Empowering Pakistani Women Entrepreneurs Working From Home',
    heroSub: isUrdu
      ? 'پورے پاکستان کی خواتین کی بنائی ہوئی دستکاری، سلائی، گھریلو کھانے اور آن لائن خدمات دریافت کریں۔'
      : 'Discover authentic handmade products, tailoring, homemade delicacies, and trusted home-based services across Pakistan.',
    discover: isUrdu ? 'مارکیٹ' : 'Marketplace',
    sellerStudio: isUrdu ? 'سیلر اسٹوڈیو' : 'Seller Studio',
    adminPanel: isUrdu ? 'ایڈمن' : 'Admin',
    searchPlaceholder: isUrdu
      ? 'مصنوعات، خدمات، شہر یا ہنرمند تلاش کریں...'
      : 'Search crafts, food, stitching, city, or seller...',
    allCategories: isUrdu ? 'تمام اقسام' : 'All Categories',
    allCities: isUrdu ? 'تمام شہر' : 'All Cities',
    favorites: isUrdu ? 'پسندیدہ' : 'Favorites',
    enquiries: isUrdu ? 'پیغامات' : 'Enquiries',
    tips: isUrdu ? 'کاروباری مشورے' : 'Business Tips',
  };

  const approvedListings = useMemo(
    () => listings.filter((item) => item.moderationStatus === 'approved'),
    [listings],
  );

  const filteredListings = useMemo(() => {
    const q = query.trim().toLowerCase();
    const list = approvedListings.filter((item) => {
      const cat = CATEGORIES.find((c) => c.id === item.categoryId);
      const matchesQ =
        !q ||
        item.title.toLowerCase().includes(q) ||
        item.description.toLowerCase().includes(q) ||
        item.sellerName.toLowerCase().includes(q) ||
        item.city.toLowerCase().includes(q) ||
        (cat?.nameEn.toLowerCase().includes(q) ?? false);
      const matchesCat = selectedCategory === 'all' || item.categoryId === selectedCategory;
      const matchesCity = selectedCity === 'all' || item.city === selectedCity;
      return matchesQ && matchesCat && matchesCity;
    });

    if (sortBy === 'price_asc') return [...list].sort((a, b) => a.pricePkr - b.pricePkr);
    if (sortBy === 'price_desc') return [...list].sort((a, b) => b.pricePkr - a.pricePkr);
    if (sortBy === 'popular') return [...list].sort((a, b) => (b.views || 0) - (a.views || 0));
    return list;
  }, [approvedListings, query, selectedCategory, selectedCity, sortBy]);

  const toggleFavorite = (id) => {
    setFavorites((prev) => {
      const exists = prev.includes(id);
      showToast(exists ? 'Removed from favorites.' : 'Saved to favorites.');
      return exists ? prev.filter((x) => x !== id) : [...prev, id];
    });
  };

  const openProductModal = (product) => {
    setListings((prev) =>
      prev.map((item) => (item.id === product.id ? { ...item, views: (item.views || 0) + 1 } : item)),
    );
    setActiveProduct({ ...product, views: (product.views || 0) + 1 });
  };

  const handleSendEnquiry = (e) => {
    e.preventDefault();
    if (!activeProduct) return;
    if (!enquiryForm.name.trim() || !enquiryForm.message.trim()) {
      showToast('Please enter your name and message.');
      return;
    }
    const created = {
      id: `enq-${Date.now()}`,
      productId: activeProduct.id,
      productTitle: activeProduct.title,
      customerName: enquiryForm.name.trim(),
      customerPhone: enquiryForm.phone.trim() || '+923001234567',
      message: enquiryForm.message.trim(),
      status: 'Unread',
      createdAt: 'Just now',
    };
    setEnquiries((prev) => [created, ...prev]);
    setEnquiryForm({ name: '', phone: '+92', message: '' });
    showToast(`Enquiry sent to ${activeProduct.sellerName}!`);
  };

  const handleSubmitReview = (e) => {
    e.preventDefault();
    if (!activeProduct || !reviewForm.author.trim() || !reviewForm.comment.trim()) return;
    const rev = {
      id: `rev-${Date.now()}`,
      author: reviewForm.author.trim(),
      rating: Number(reviewForm.rating),
      comment: reviewForm.comment.trim(),
    };
    setListings((prev) =>
      prev.map((item) =>
        item.id === activeProduct.id ? { ...item, reviews: [rev, ...(item.reviews || [])] } : item,
      ),
    );
    setActiveProduct((prev) => (prev ? { ...prev, reviews: [rev, ...(prev.reviews || [])] } : prev));
    setReviewForm({ author: '', rating: 5, comment: '' });
    showToast('Review added!');
  };

  const handleImageFile = (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      if (typeof reader.result === 'string') {
        setNewProduct((prev) => ({ ...prev, image: reader.result }));
      }
    };
    reader.readAsDataURL(file);
  };

  const handlePublishListing = (status) => {
    const price = Number(newProduct.pricePkr);
    if (newProduct.title.trim().length < 2 || newProduct.description.trim().length < 5 || !price) {
      showToast('Please enter title, description, and valid PKR price.');
      return;
    }
    const created = {
      id: `hg-${Date.now()}`,
      title: newProduct.title.trim(),
      description: newProduct.description.trim(),
      categoryId: newProduct.categoryId,
      pricePkr: price,
      city: newProduct.city,
      sellerName: sellerProfile.businessName || sellerProfile.fullName,
      whatsapp: sellerProfile.whatsapp || '+923001234567',
      deliveryInfo: newProduct.deliveryInfo.trim() || 'Cash on Delivery',
      availability: 'Available',
      moderationStatus: status,
      views: 0,
      image: newProduct.image || '/images/craft.jpg',
      reviews: [],
    };
    setListings((prev) => [created, ...prev]);
    setNewProduct({
      title: '',
      description: '',
      categoryId: CATEGORIES[0].id,
      pricePkr: '',
      city: sellerProfile.city || 'Lahore',
      deliveryInfo: 'Cash on Delivery / Courier available',
      image: '/images/craft.jpg',
    });
    setSellerTab('dashboard');
    showToast(
      status === 'pending'
        ? 'Listing submitted for Admin approval (approve it in the Admin tab!).'
        : 'Listing saved as draft.',
    );
  };

  const moderateListing = (id, status) => {
    setListings((prev) => prev.map((item) => (item.id === id ? { ...item, moderationStatus: status } : item)));
    showToast(`Listing marked as ${status}.`);
  };

  const deleteListing = (id) => {
    setListings((prev) => prev.filter((item) => item.id !== id));
    showToast('Listing removed.');
  };

  const pendingCount = listings.filter((i) => i.moderationStatus === 'pending').length;

  return (
    <div className="app-shell">
      {/* Sticky Header */}
      <header className="topbar">
        <div className="topbar-inner">
          <div
            className="brand"
            onClick={() => {
              setRoleMode('customer');
              setCustomerTab('discover');
            }}
          >
            <img src="/images/logo.jpg" alt="HunarGhar Logo" className="brand-logo" />
            <div>
              <h1 className="brand-title">HunarGhar</h1>
              <p className="brand-sub">{t.tagline}</p>
            </div>
          </div>

          <div className="nav-actions">
            <div className="pill-tabs" role="tablist" aria-label="Workspace mode">
              <button
                className={`pill-tab ${roleMode === 'customer' ? 'active' : ''}`}
                onClick={() => setRoleMode('customer')}
              >
                <ShoppingBag size={15} /> {t.discover}
              </button>
              <button
                className={`pill-tab ${roleMode === 'seller' ? 'active' : ''}`}
                onClick={() => setRoleMode('seller')}
              >
                <Store size={15} /> {t.sellerStudio}
              </button>
              <button
                className={`pill-tab ${roleMode === 'admin' ? 'active' : ''}`}
                onClick={() => setRoleMode('admin')}
              >
                <ShieldCheck size={15} /> {t.adminPanel} {pendingCount > 0 ? `(${pendingCount})` : ''}
              </button>
            </div>

            <button
              className="btn btn-cream"
              onClick={() => setLang((prev) => (prev === 'en' ? 'ur' : 'en'))}
              title="Toggle English / Urdu"
            >
              <Languages size={16} />
              {isUrdu ? 'English' : 'اردو'}
            </button>
          </div>
        </div>
      </header>

      <main className="main-container">
        {/* CUSTOMER VIEW */}
        {roleMode === 'customer' && (
          <>
            <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap', marginBottom: 16 }}>
              <button
                className={`btn ${customerTab === 'discover' ? 'btn-emerald' : 'btn-cream'}`}
                onClick={() => setCustomerTab('discover')}
              >
                <ShoppingBag size={16} /> {t.discover}
              </button>
              <button
                className={`btn ${customerTab === 'favorites' ? 'btn-emerald' : 'btn-cream'}`}
                onClick={() => setCustomerTab('favorites')}
              >
                <Heart size={16} /> {t.favorites} ({favorites.length})
              </button>
              <button
                className={`btn ${customerTab === 'enquiries' ? 'btn-emerald' : 'btn-cream'}`}
                onClick={() => setCustomerTab('enquiries')}
              >
                <Mail size={16} /> {t.enquiries} ({enquiries.length})
              </button>
              <button
                className={`btn ${customerTab === 'tips' ? 'btn-emerald' : 'btn-cream'}`}
                onClick={() => setCustomerTab('tips')}
              >
                <Lightbulb size={16} /> {t.tips}
              </button>
            </div>

            {customerTab === 'discover' && (
              <>
                <section className="hero">
                  <img src="/images/hero.jpg" alt="Pakistani Women Artisans" className="hero-bg" />
                  <div className="hero-overlay">
                    <span className="hero-badge">Made With Skill Across Pakistan</span>
                    <h2>{t.heroTitle}</h2>
                    <p>{t.heroSub}</p>
                    <div style={{ display: 'flex', gap: 10, flexWrap: 'wrap' }}>
                      <button
                        className="btn btn-dark"
                        onClick={() => {
                          setRoleMode('seller');
                          setSellerTab('add');
                        }}
                      >
                        <Plus size={16} /> Start Selling From Home
                      </button>
                      <button className="btn btn-cream" onClick={() => setCustomerTab('tips')}>
                        <Lightbulb size={16} /> Entrepreneur Guides
                      </button>
                    </div>
                  </div>
                </section>

                <section className="card search-bar-panel">
                  <div style={{ position: 'relative' }}>
                    <input
                      className="input"
                      value={query}
                      onChange={(e) => setQuery(e.target.value)}
                      placeholder={t.searchPlaceholder}
                    />
                  </div>
                  <select
                    className="select"
                    value={selectedCategory}
                    onChange={(e) => setSelectedCategory(e.target.value)}
                  >
                    <option value="all">{t.allCategories}</option>
                    {CATEGORIES.map((c) => (
                      <option key={c.id} value={c.id}>
                        {isUrdu ? c.nameUr : c.nameEn}
                      </option>
                    ))}
                  </select>
                  <select
                    className="select"
                    value={selectedCity}
                    onChange={(e) => setSelectedCity(e.target.value)}
                  >
                    <option value="all">{t.allCities}</option>
                    {PAKISTAN_CITIES.map((city) => (
                      <option key={city} value={city}>
                        {city}
                      </option>
                    ))}
                  </select>
                  <select className="select" value={sortBy} onChange={(e) => setSortBy(e.target.value)}>
                    <option value="newest">Newest</option>
                    <option value="price_asc">Price: Low to High</option>
                    <option value="price_desc">Price: High to Low</option>
                    <option value="popular">Most Popular</option>
                  </select>
                  <button
                    className="btn btn-cream"
                    onClick={() => {
                      setQuery('');
                      setSelectedCategory('all');
                      setSelectedCity('all');
                      setSortBy('newest');
                    }}
                  >
                    Reset
                  </button>
                </section>

                <div className="categories-row" style={{ marginTop: 14 }}>
                  <button
                    className={`cat-chip ${selectedCategory === 'all' ? 'active' : ''}`}
                    onClick={() => setSelectedCategory('all')}
                  >
                    {t.allCategories}
                  </button>
                  {CATEGORIES.map((cat) => (
                    <button
                      key={cat.id}
                      className={`cat-chip ${selectedCategory === cat.id ? 'active' : ''}`}
                      onClick={() => setSelectedCategory(cat.id)}
                    >
                      {isUrdu ? cat.nameUr : cat.nameEn}
                    </button>
                  ))}
                </div>

                {filteredListings.length === 0 ? (
                  <div className="card" style={{ padding: 36, textAlign: 'center', marginTop: 16 }}>
                    <Search size={36} color="#00845B" />
                    <h3 style={{ color: '#044632' }}>No matching listings found</h3>
                    <p style={{ color: '#526158' }}>Try another search term, city, or category.</p>
                  </div>
                ) : (
                  <section className="products-grid">
                    {filteredListings.map((product) => {
                      const cat = CATEGORIES.find((c) => c.id === product.categoryId);
                      const isFav = favorites.includes(product.id);
                      return (
                        <article key={product.id} className="card product-card">
                          <div className="product-media">
                            <img
                              src={product.image}
                              alt={product.title}
                              onClick={() => openProductModal(product)}
                            />
                            <button
                              className="fav-float"
                              aria-label="Toggle favorite"
                              onClick={() => toggleFavorite(product.id)}
                            >
                              <Heart
                                size={18}
                                color={isFav ? '#d32f2f' : '#044632'}
                                fill={isFav ? '#d32f2f' : 'none'}
                              />
                            </button>
                            <span className="cat-tag">{isUrdu ? cat?.nameUr : cat?.nameEn}</span>
                          </div>
                          <div className="product-body">
                            <h3 className="product-title">{product.title}</h3>
                            <div className="price-pkr">{formatPkr(product.pricePkr)}</div>
                            <div className="meta-line">
                              <Store size={14} color="#00845B" /> {product.sellerName}
                            </div>
                            <div className="meta-line">
                              <MapPin size={14} color="#00845B" /> {product.city} • {product.views || 0} views
                            </div>
                            <button
                              className="btn btn-dark"
                              style={{ marginTop: 'auto', width: '100%' }}
                              onClick={() => openProductModal(product)}
                            >
                              View Details & Enquire
                            </button>
                          </div>
                        </article>
                      );
                    })}
                  </section>
                )}
              </>
            )}

            {customerTab === 'favorites' && (
              <section className="products-grid">
                {approvedListings.filter((i) => favorites.includes(i.id)).length === 0 ? (
                  <div className="card" style={{ padding: 32, gridColumn: '1 / -1', textAlign: 'center' }}>
                    <Heart size={36} color="#00845B" />
                    <h3>No saved favorites yet</h3>
                    <p style={{ color: '#526158' }}>Tap the heart icon on any listing to save it here.</p>
                  </div>
                ) : (
                  approvedListings
                    .filter((i) => favorites.includes(i.id))
                    .map((product) => (
                      <article key={product.id} className="card product-card">
                        <div className="product-media">
                          <img src={product.image} alt={product.title} onClick={() => openProductModal(product)} />
                          <button className="fav-float" onClick={() => toggleFavorite(product.id)}>
                            <Heart size={18} color="#d32f2f" fill="#d32f2f" />
                          </button>
                        </div>
                        <div className="product-body">
                          <h3 className="product-title">{product.title}</h3>
                          <div className="price-pkr">{formatPkr(product.pricePkr)}</div>
                          <div className="meta-line">{product.sellerName} • {product.city}</div>
                          <button className="btn btn-dark" onClick={() => openProductModal(product)}>
                            View Details
                          </button>
                        </div>
                      </article>
                    ))
                )}
              </section>
            )}

            {customerTab === 'enquiries' && (
              <div style={{ display: 'grid', gap: 12 }}>
                {enquiries.map((enq) => (
                  <div key={enq.id} className="card" style={{ padding: 16 }}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                      <strong style={{ color: '#044632' }}>{enq.productTitle}</strong>
                      <span className="badge">{enq.status}</span>
                    </div>
                    <p style={{ margin: '8px 0 4px' }}>{enq.message}</p>
                    <small style={{ color: '#526158' }}>
                      {enq.customerName} ({enq.customerPhone}) • {enq.createdAt}
                    </small>
                  </div>
                ))}
              </div>
            )}

            {customerTab === 'tips' && <TipsGrid isUrdu={isUrdu} />}
          </>
        )}

        {/* SELLER VIEW */}
        {roleMode === 'seller' && (
          <>
            <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap', marginBottom: 16 }}>
              <button
                className={`btn ${sellerTab === 'dashboard' ? 'btn-emerald' : 'btn-cream'}`}
                onClick={() => setSellerTab('dashboard')}
              >
                Dashboard & My Listings
              </button>
              <button
                className={`btn ${sellerTab === 'add' ? 'btn-emerald' : 'btn-cream'}`}
                onClick={() => setSellerTab('add')}
              >
                <Plus size={16} /> Add Product / Service
              </button>
              <button
                className={`btn ${sellerTab === 'enquiries' ? 'btn-emerald' : 'btn-cream'}`}
                onClick={() => setSellerTab('enquiries')}
              >
                Customer Enquiries ({enquiries.length})
              </button>
              <button
                className={`btn ${sellerTab === 'profile' ? 'btn-emerald' : 'btn-cream'}`}
                onClick={() => setSellerTab('profile')}
              >
                Shop Profile
              </button>
              <button
                className={`btn ${sellerTab === 'tips' ? 'btn-emerald' : 'btn-cream'}`}
                onClick={() => setSellerTab('tips')}
              >
                Business Tips
              </button>
            </div>

            {sellerTab === 'dashboard' && (
              <>
                <div className="stats-grid">
                  <div className="card stat-card">
                    <span className="badge">Active Listings</span>
                    <div className="stat-value">{approvedListings.length}</div>
                    <small style={{ color: '#526158' }}>Live on HunarGhar</small>
                  </div>
                  <div className="card stat-card">
                    <span className="badge">Total Views</span>
                    <div className="stat-value">
                      {listings.reduce((sum, item) => sum + (item.views || 0), 0)}
                    </div>
                    <small style={{ color: '#526158' }}>Across all listings</small>
                  </div>
                  <div className="card stat-card">
                    <span className="badge">Enquiries</span>
                    <div className="stat-value">{enquiries.length}</div>
                    <small style={{ color: '#526158' }}>Direct buyer leads</small>
                  </div>
                  <div className="card stat-card">
                    <span className="badge">Saved Favorites</span>
                    <div className="stat-value">{favorites.length}</div>
                    <small style={{ color: '#526158' }}>Buyer shortlists</small>
                  </div>
                </div>

                <div style={{ display: 'grid', gap: 12 }}>
                  {listings.map((item) => (
                    <div
                      key={item.id}
                      className="card"
                      style={{
                        padding: 14,
                        display: 'flex',
                        gap: 14,
                        alignItems: 'center',
                        flexWrap: 'wrap',
                      }}
                    >
                      <img
                        src={item.image}
                        alt={item.title}
                        style={{ width: 76, height: 76, borderRadius: 12, objectFit: 'cover' }}
                      />
                      <div style={{ flex: 1, minWidth: 200 }}>
                        <div style={{ display: 'flex', gap: 8, alignItems: 'center', flexWrap: 'wrap' }}>
                          <strong style={{ color: '#044632' }}>{item.title}</strong>
                          <span className={`badge ${item.moderationStatus}`}>{item.moderationStatus}</span>
                        </div>
                        <div className="price-pkr">{formatPkr(item.pricePkr)}</div>
                        <small style={{ color: '#526158' }}>
                          {item.city} • {item.views || 0} views
                        </small>
                      </div>
                      <button className="btn btn-danger" onClick={() => deleteListing(item.id)}>
                        <Trash2 size={15} /> Delete
                      </button>
                    </div>
                  ))}
                </div>
              </>
            )}

            {sellerTab === 'add' && (
              <div className="card" style={{ padding: 22, maxWidth: 680 }}>
                <h2 style={{ marginTop: 0, color: '#044632' }}>Add New Product or Service</h2>
                <div style={{ display: 'grid', gap: 12 }}>
                  <input
                    className="input"
                    placeholder="Product or Service Title *"
                    value={newProduct.title}
                    onChange={(e) => setNewProduct({ ...newProduct, title: e.target.value })}
                  />
                  <textarea
                    className="textarea"
                    rows={3}
                    placeholder="Describe materials, sizes, customization, or service details *"
                    value={newProduct.description}
                    onChange={(e) => setNewProduct({ ...newProduct, description: e.target.value })}
                  />
                  <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 10 }}>
                    <select
                      className="select"
                      value={newProduct.categoryId}
                      onChange={(e) => setNewProduct({ ...newProduct, categoryId: e.target.value })}
                    >
                      {CATEGORIES.map((c) => (
                        <option key={c.id} value={c.id}>
                          {c.nameEn}
                        </option>
                      ))}
                    </select>
                    <input
                      className="input"
                      type="number"
                      placeholder="Price (PKR) *"
                      value={newProduct.pricePkr}
                      onChange={(e) => setNewProduct({ ...newProduct, pricePkr: e.target.value })}
                    />
                  </div>
                  <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 10 }}>
                    <select
                      className="select"
                      value={newProduct.city}
                      onChange={(e) => setNewProduct({ ...newProduct, city: e.target.value })}
                    >
                      {PAKISTAN_CITIES.map((city) => (
                        <option key={city} value={city}>
                          {city}
                        </option>
                      ))}
                    </select>
                    <input
                      className="input"
                      placeholder="Delivery details"
                      value={newProduct.deliveryInfo}
                      onChange={(e) => setNewProduct({ ...newProduct, deliveryInfo: e.target.value })}
                    />
                  </div>
                  <div>
                    <label style={{ display: 'block', fontSize: '0.85rem', fontWeight: 600, marginBottom: 6 }}>
                      Upload Product Photo (optional)
                    </label>
                    <input type="file" accept="image/*" onChange={handleImageFile} />
                  </div>
                  <div style={{ display: 'flex', gap: 10, marginTop: 6 }}>
                    <button className="btn btn-cream" onClick={() => handlePublishListing('draft')}>
                      Save Draft
                    </button>
                    <button className="btn btn-dark" onClick={() => handlePublishListing('pending')}>
                      Submit for Review
                    </button>
                  </div>
                </div>
              </div>
            )}

            {sellerTab === 'enquiries' && (
              <div style={{ display: 'grid', gap: 12 }}>
                {enquiries.map((enq) => (
                  <div key={enq.id} className="card" style={{ padding: 16 }}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: 8 }}>
                      <div>
                        <strong style={{ color: '#044632' }}>{enq.customerName}</strong>
                        <div style={{ fontSize: '0.85rem', color: '#00845B' }}>{enq.productTitle}</div>
                      </div>
                      <span className="badge">{enq.status}</span>
                    </div>
                    <p style={{ margin: '10px 0' }}>{enq.message}</p>
                    <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
                      <a
                        className="btn btn-emerald"
                        style={{ textDecoration: 'none' }}
                        target="_blank"
                        rel="noreferrer"
                        href={`https://wa.me/${enq.customerPhone.replace(/\D/g, '')}?text=${encodeURIComponent(
                          `Assalam-o-Alaikum ${enq.customerName}, thank you for contacting us on HunarGhar regarding "${enq.productTitle}"!`,
                        )}`}
                      >
                        <MessageCircle size={15} /> Reply on WhatsApp
                      </a>
                      <button
                        className="btn btn-cream"
                        onClick={() =>
                          setEnquiries((prev) =>
                            prev.map((item) => (item.id === enq.id ? { ...item, status: 'Replied' } : item)),
                          )
                        }
                      >
                        Mark Replied
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            )}

            {sellerTab === 'profile' && (
              <div className="card" style={{ padding: 22, maxWidth: 640 }}>
                <h2 style={{ marginTop: 0, color: '#044632' }}>Seller Business Profile</h2>
                <div style={{ display: 'grid', gap: 12 }}>
                  <input
                    className="input"
                    value={sellerProfile.fullName}
                    onChange={(e) => setSellerProfile({ ...sellerProfile, fullName: e.target.value })}
                    placeholder="Full Name"
                  />
                  <input
                    className="input"
                    value={sellerProfile.businessName}
                    onChange={(e) => setSellerProfile({ ...sellerProfile, businessName: e.target.value })}
                    placeholder="Business / Shop Name"
                  />
                  <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 10 }}>
                    <select
                      className="select"
                      value={sellerProfile.city}
                      onChange={(e) => setSellerProfile({ ...sellerProfile, city: e.target.value })}
                    >
                      {PAKISTAN_CITIES.map((city) => (
                        <option key={city} value={city}>
                          {city}
                        </option>
                      ))}
                    </select>
                    <input
                      className="input"
                      value={sellerProfile.area}
                      onChange={(e) => setSellerProfile({ ...sellerProfile, area: e.target.value })}
                      placeholder="Area / Neighbourhood"
                    />
                  </div>
                  <input
                    className="input"
                    value={sellerProfile.whatsapp}
                    onChange={(e) => setSellerProfile({ ...sellerProfile, whatsapp: e.target.value })}
                    placeholder="Public WhatsApp (+92...)"
                  />
                  <input
                    className="input"
                    value={sellerProfile.availability}
                    onChange={(e) => setSellerProfile({ ...sellerProfile, availability: e.target.value })}
                    placeholder="Working Hours"
                  />
                  <textarea
                    className="textarea"
                    rows={3}
                    value={sellerProfile.bio}
                    onChange={(e) => setSellerProfile({ ...sellerProfile, bio: e.target.value })}
                    placeholder="Short business bio & skills"
                  />
                  <button className="btn btn-dark" onClick={() => showToast('Business profile saved!')}>
                    Save Business Profile
                  </button>
                </div>
              </div>
            )}

            {sellerTab === 'tips' && <TipsGrid isUrdu={isUrdu} />}
          </>
        )}

        {/* ADMIN VIEW */}
        {roleMode === 'admin' && (
          <div style={{ display: 'grid', gap: 12 }}>
            <div className="card" style={{ padding: 18, background: '#044632', color: '#fff' }}>
              <h2 style={{ margin: 0 }}>HunarGhar Admin Moderation</h2>
              <p style={{ margin: '6px 0 0', opacity: 0.9 }}>
                Review pending seller listings before they appear on the public marketplace.
              </p>
            </div>
            {listings.map((item) => (
              <div
                key={item.id}
                className="card"
                style={{ padding: 14, display: 'flex', gap: 14, alignItems: 'center', flexWrap: 'wrap' }}
              >
                <img
                  src={item.image}
                  alt={item.title}
                  style={{ width: 72, height: 72, borderRadius: 12, objectFit: 'cover' }}
                />
                <div style={{ flex: 1, minWidth: 220 }}>
                  <div style={{ display: 'flex', gap: 8, alignItems: 'center', flexWrap: 'wrap' }}>
                    <strong>{item.title}</strong>
                    <span className={`badge ${item.moderationStatus}`}>{item.moderationStatus}</span>
                  </div>
                  <div style={{ fontSize: '0.88rem', color: '#00845B', fontWeight: 600 }}>
                    {formatPkr(item.pricePkr)} • {item.sellerName} ({item.city})
                  </div>
                  <small style={{ color: '#526158' }}>{item.description}</small>
                </div>
                <div style={{ display: 'flex', gap: 8 }}>
                  {item.moderationStatus !== 'approved' && (
                    <button className="btn btn-emerald" onClick={() => moderateListing(item.id, 'approved')}>
                      <CheckCircle size={15} /> Approve
                    </button>
                  )}
                  {item.moderationStatus !== 'rejected' && (
                    <button className="btn btn-cream" onClick={() => moderateListing(item.id, 'rejected')}>
                      Reject
                    </button>
                  )}
                  <button className="btn btn-danger" onClick={() => deleteListing(item.id)}>
                    <Trash2 size={15} />
                  </button>
                </div>
              </div>
            ))}
          </div>
        )}
      </main>

      {/* Product Detail & Enquiry Modal */}
      {activeProduct && (
        <div className="modal-backdrop" onClick={() => setActiveProduct(null)}>
          <div className="modal-panel" onClick={(e) => e.stopPropagation()}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 12 }}>
              <span className="badge">{activeProduct.availability}</span>
              <button className="btn btn-cream" onClick={() => setActiveProduct(null)}>
                <X size={16} /> Close
              </button>
            </div>
            <img
              src={activeProduct.image}
              alt={activeProduct.title}
              style={{ width: '100%', height: 240, objectFit: 'cover', borderRadius: 16 }}
            />
            <h2 style={{ margin: '14px 0 4px', color: '#044632' }}>{activeProduct.title}</h2>
            <div className="price-pkr" style={{ fontSize: '1.25rem' }}>
              {formatPkr(activeProduct.pricePkr)}
            </div>
            <p style={{ color: '#526158', lineHeight: 1.55 }}>{activeProduct.description}</p>
            <div className="meta-line" style={{ marginBottom: 12 }}>
              <Store size={15} color="#00845B" /> {activeProduct.sellerName} •{' '}
              <MapPin size={15} color="#00845B" /> {activeProduct.city} • {activeProduct.deliveryInfo}
            </div>

            <div style={{ display: 'flex', gap: 10, flexWrap: 'wrap', marginBottom: 18 }}>
              <a
                className="btn btn-emerald"
                style={{ textDecoration: 'none' }}
                target="_blank"
                rel="noreferrer"
                href={`https://wa.me/${activeProduct.whatsapp.replace(/\D/g, '')}?text=${encodeURIComponent(
                  `Assalam-o-Alaikum, I found "${activeProduct.title}" on HunarGhar and would like to enquire.`,
                )}`}
              >
                <MessageCircle size={16} /> Chat on WhatsApp
              </a>
              <button className="btn btn-cream" onClick={() => toggleFavorite(activeProduct.id)}>
                <Heart
                  size={16}
                  color={favorites.includes(activeProduct.id) ? '#d32f2f' : '#044632'}
                  fill={favorites.includes(activeProduct.id) ? '#d32f2f' : 'none'}
                />
                {favorites.includes(activeProduct.id) ? 'Saved' : 'Save Favorite'}
              </button>
            </div>

            <form onSubmit={handleSendEnquiry} className="card" style={{ padding: 14, background: '#fff', marginBottom: 16 }}>
              <h3 style={{ margin: '0 0 8px', color: '#044632' }}>Send Direct Enquiry</h3>
              <div style={{ display: 'grid', gap: 8 }}>
                <input
                  className="input"
                  placeholder="Your Name *"
                  value={enquiryForm.name}
                  onChange={(e) => setEnquiryForm({ ...enquiryForm, name: e.target.value })}
                />
                <input
                  className="input"
                  placeholder="Mobile Number (+92...) *"
                  value={enquiryForm.phone}
                  onChange={(e) => setEnquiryForm({ ...enquiryForm, phone: e.target.value })}
                />
                <textarea
                  className="textarea"
                  rows={2}
                  placeholder="Ask about sizes, customization, or delivery..."
                  value={enquiryForm.message}
                  onChange={(e) => setEnquiryForm({ ...enquiryForm, message: e.target.value })}
                />
                <button type="submit" className="btn btn-dark">
                  Send Enquiry
                </button>
              </div>
            </form>

            <div>
              <h3 style={{ margin: '0 0 8px', color: '#044632' }}>
                Reviews ({activeProduct.reviews?.length || 0})
              </h3>
              <div style={{ display: 'grid', gap: 8, marginBottom: 12 }}>
                {(activeProduct.reviews || []).map((rev) => (
                  <div key={rev.id} className="card" style={{ padding: 10, background: '#fff' }}>
                    <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                      <strong>{rev.author}</strong>
                      <span style={{ color: '#d97706', display: 'inline-flex', alignItems: 'center', gap: 3 }}>
                        <Star size={14} fill="#d97706" /> {rev.rating}/5
                      </span>
                    </div>
                    <p style={{ margin: '4px 0 0', fontSize: '0.88rem' }}>{rev.comment}</p>
                  </div>
                ))}
              </div>
              <form onSubmit={handleSubmitReview} style={{ display: 'grid', gap: 8 }}>
                <div style={{ display: 'grid', gridTemplateColumns: '2fr 1fr', gap: 8 }}>
                  <input
                    className="input"
                    placeholder="Your Name"
                    value={reviewForm.author}
                    onChange={(e) => setReviewForm({ ...reviewForm, author: e.target.value })}
                  />
                  <select
                    className="select"
                    value={reviewForm.rating}
                    onChange={(e) => setReviewForm({ ...reviewForm, rating: Number(e.target.value) })}
                  >
                    {[5, 4, 3, 2, 1].map((r) => (
                      <option key={r} value={r}>
                        {r} Stars
                      </option>
                    ))}
                  </select>
                </div>
                <input
                  className="input"
                  placeholder="Write a review..."
                  value={reviewForm.comment}
                  onChange={(e) => setReviewForm({ ...reviewForm, comment: e.target.value })}
                />
                <button type="submit" className="btn btn-cream">
                  Add Review
                </button>
              </form>
            </div>
          </div>
        </div>
      )}

      {toast && <div className="toast">{toast}</div>}

      <footer className="footer">
        <strong>HunarGhar (ہنر گھر)</strong> — Empowering Women Entrepreneurs Across Pakistan • Built with React & Vite
      </footer>
    </div>
  );
}

function TipsGrid({ isUrdu }) {
  return (
    <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(260px, 1fr))', gap: 14 }}>
      {BUSINESS_TIPS.map((tip) => (
        <div key={tip.id} className="card" style={{ padding: 18 }}>
          <span className="badge">{tip.category}</span>
          <h3 style={{ color: '#044632', margin: '10px 0 6px' }}>
            {isUrdu ? tip.titleUr : tip.titleEn}
          </h3>
          <p style={{ color: '#00845B', fontWeight: 600, fontSize: '0.88rem', margin: '0 0 8px' }}>
            {isUrdu ? tip.summaryUr : tip.summaryEn}
          </p>
          <p style={{ color: '#526158', fontSize: '0.88rem', lineHeight: 1.5, margin: 0 }}>{tip.bodyEn}</p>
        </div>
      ))}
    </div>
  );
}
