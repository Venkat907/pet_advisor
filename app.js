/* ====================================================
   ClimatePet - Complete Frontend Application Logic
   app.js
   ==================================================== */

'use strict';

// =============================================
// STATE MANAGEMENT
// =============================================
// Initialize Supabase
const SUPABASE_URL = 'https://sxuumgdbytdjrbpfjnzv.supabase.co';
const SUPABASE_ANON_KEY = 'eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InN4dXVtZ2RieXRkanJicGZqbnp2Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODQ5ODkzNTMsImV4cCI6MjEwMDU2NTM1M30.5wIB_KXHjYpcaBwHr80G_M9tbldBEoC-mtyHqykmJc0';

// Backend API base URL — points to Render in production, localhost in development
const API_BASE = window.location.hostname === 'localhost' || window.location.hostname === '127.0.0.1'
    ? ''  // relative URLs work fine on localhost (Spring Boot serves everything)
    : 'https://pet-advisor-backend.onrender.com';  // ← Render backend URL (update after deployment)


function getSupabase() {
    if (window._supabaseInstance) return window._supabaseInstance;
    try {
        if (window.supabase && typeof window.supabase.createClient === 'function') {
            window._supabaseInstance = window.supabase.createClient(SUPABASE_URL, SUPABASE_ANON_KEY);
            return window._supabaseInstance;
        }
    } catch (e) {
        console.error("Supabase init error:", e);
    }
    return null;
}

const App = {
    token: localStorage.getItem('cp_token') || null,
    user: JSON.parse(localStorage.getItem('cp_user') || 'null'),
    currentWeather: null,
    allAnimals: [],
    adminChart: null,
    theme: localStorage.getItem('cp_theme') || 'light',
};

// =============================================
// INITIALIZATION
// =============================================
document.addEventListener('DOMContentLoaded', () => {
    applyTheme();
    restoreSession();
    showSection('landing');
    loadAllAnimals();
    runDemoEngine();
});

// =============================================
// THEME MANAGEMENT
// =============================================
function applyTheme() {
    if (App.theme === 'dark') {
        document.documentElement.classList.add('dark');
    } else {
        document.documentElement.classList.remove('dark');
    }
}

function toggleTheme() {
    App.theme = App.theme === 'dark' ? 'light' : 'dark';
    localStorage.setItem('cp_theme', App.theme);
    applyTheme();
}

// =============================================
// SESSION MANAGEMENT
// =============================================
async function restoreSession() {
    const client = getSupabase();
    if (!client) return;
    try {
        // Check Supabase session first
        const { data, error } = await client.auth.getSession();
        if (data && data.session) {
            if (App.token && App.user) {
                updateAuthUI(true);
            } else {
                await syncWithBackend(data.session.user.email);
            }
        } else {
            logout(false);
        }

        // Set up auth state listener
        client.auth.onAuthStateChange(async (event, session) => {
            if (event === 'SIGNED_IN' && session) {
                if (!App.token) await syncWithBackend(session.user.email);
            } else if (event === 'SIGNED_OUT') {
                logout(false);
            }
        });
    } catch (err) {
        console.warn("restoreSession error:", err);
    }
}

function updateAuthUI(loggedIn) {
    const authButtons = document.getElementById('auth-buttons');
    const userProfile = document.getElementById('user-profile');
    const navDashboard = document.getElementById('nav-dashboard');
    const navAdmin = document.getElementById('nav-admin');

    if (loggedIn && App.user) {
        authButtons.classList.add('hidden');
        userProfile.classList.remove('hidden');
        userProfile.classList.add('flex');
        const name = App.user.fullName || App.user.email || 'User';
        document.getElementById('user-display-name').textContent = name;

        if (navDashboard) navDashboard.classList.remove('hidden');

        if (App.user.role === 'ROLE_ADMIN') {
            if (navAdmin) navAdmin.classList.remove('hidden');
        }
    } else {
        authButtons.classList.remove('hidden');
        userProfile.classList.add('hidden');
        userProfile.classList.remove('flex');
        if (navDashboard) navDashboard.classList.add('hidden');
        if (navAdmin) navAdmin.classList.add('hidden');
    }
}

async function logout(callSupabase = true) {
    const client = getSupabase();
    if (callSupabase && client) {
        try { await client.auth.signOut(); } catch(e){}
    }
    App.token = null;
    App.user = null;
    localStorage.removeItem('cp_token');
    localStorage.removeItem('cp_user');
    updateAuthUI(false);
    showSection('landing');
    if (callSupabase) showToast('You have been logged out.', 'info');
}

// =============================================
// SECTION NAVIGATION
// =============================================
function showSection(name) {
    if (name === 'dashboard' && !App.token) {
        showToast('Please login to access the dashboard.', 'info');
        openAuthModal();
        name = 'landing';
    }

    const sections = ['landing', 'dashboard', 'details', 'compare', 'admin'];
    sections.forEach(s => {
        const el = document.getElementById(`${s}-section`);
        if (el) el.classList.add('hidden');
    });

    const target = document.getElementById(`${name}-section`);
    if (target) {
        target.classList.remove('hidden');
        window.scrollTo({ top: 0, behavior: 'smooth' });
    }

    if (name === 'dashboard') {
        loadDashboard();
    } else if (name === 'compare') {
        loadCompareSelector();
    } else if (name === 'admin') {
        if (!App.token || App.user?.role !== 'ROLE_ADMIN') {
            showToast('Admin access required. Please login with an admin account.', 'error');
            showSection('landing');
            return;
        }
        loadAdminDashboard();
    }
}

// =============================================
// AUTH MODAL & SUPABASE LOGIC
// =============================================
let currentAuthView = 'login'; // 'login', 'register'

function openAuthModal() {
    console.log("openAuthModal triggered");
    const modal = document.getElementById('auth-modal');
    if (modal) {
        modal.style.setProperty('display', 'flex', 'important');
        switchAuthView('login');
    } else {
        alert("auth-modal element missing from DOM");
    }
}

function closeAuthModal() {
    const modal = document.getElementById('auth-modal');
    if (modal) {
        modal.style.setProperty('display', 'none', 'important');
    }
}

window.openAuthModal = openAuthModal;
window.closeAuthModal = closeAuthModal;
window.switchAuthView = switchAuthView;
window.handleForgotPassword = handleForgotPassword;
window.handleAuthSubmit = handleAuthSubmit;

function switchAuthView(view) {
    currentAuthView = view;
    const isLogin = view === 'login';
    
    // Update tabs
    const tabLogin = document.getElementById('tab-login');
    const tabReg = document.getElementById('tab-register');
    
    if (isLogin) {
        tabLogin.className = "flex-1 py-1.5 text-xs font-bold rounded-md bg-white dark:bg-slate-900 shadow-sm text-brand-600 transition-all";
        tabReg.className = "flex-1 py-1.5 text-xs font-bold rounded-md text-slate-500 hover:text-slate-700 dark:text-slate-400 transition-all";
        
        document.getElementById('auth-modal-title').textContent = 'Welcome Back';
        document.getElementById('auth-modal-subtitle').textContent = 'Login to your account.';
        document.getElementById('auth-submit-btn').textContent = 'Sign In';
        document.getElementById('auth-confirm-password-container').classList.add('hidden');
        document.getElementById('auth-confirm-password').removeAttribute('required');
        document.getElementById('btn-forgot-pwd').classList.remove('hidden');
    } else {
        tabReg.className = "flex-1 py-1.5 text-xs font-bold rounded-md bg-white dark:bg-slate-900 shadow-sm text-brand-600 transition-all";
        tabLogin.className = "flex-1 py-1.5 text-xs font-bold rounded-md text-slate-500 hover:text-slate-700 dark:text-slate-400 transition-all";
        
        document.getElementById('auth-modal-title').textContent = 'Create Account';
        document.getElementById('auth-modal-subtitle').textContent = 'Sign up to get started.';
        document.getElementById('auth-submit-btn').textContent = 'Sign Up';
        document.getElementById('auth-confirm-password-container').classList.remove('hidden');
        document.getElementById('auth-confirm-password').setAttribute('required', 'true');
        document.getElementById('btn-forgot-pwd').classList.add('hidden');
    }
    
    document.getElementById('auth-status').textContent = '';
    document.getElementById('auth-password').value = '';
    document.getElementById('auth-confirm-password').value = '';
}

async function handleForgotPassword() {
    const email = document.getElementById('auth-email').value.trim();
    const status = document.getElementById('auth-status');
    const client = getSupabase();
    
    if (!email) {
        status.textContent = 'Please enter your email address first.';
        status.className = 'text-xs text-center font-bold text-rose-500';
        return;
    }
    if (!client) {
        status.textContent = 'Supabase SDK not loaded.';
        status.className = 'text-xs text-center font-bold text-rose-500';
        return;
    }
    
    status.textContent = 'Sending reset link...';
    status.className = 'text-xs text-center font-bold text-slate-400';
    
    const { data, error } = await client.auth.resetPasswordForEmail(email, {
        redirectTo: window.location.origin
    });
    
    if (error) {
        status.textContent = error.message;
        status.className = 'text-xs text-center font-bold text-rose-500';
    } else {
        status.textContent = 'Password reset link sent to your email!';
        status.className = 'text-xs text-center font-bold text-brand-500';
    }
}

async function handleAuthSubmit(event) {
    event.preventDefault();
    const email = document.getElementById('auth-email').value.trim();
    const password = document.getElementById('auth-password').value;
    const status = document.getElementById('auth-status');
    const submitBtn = document.getElementById('auth-submit-btn');
    const client = getSupabase();

    if (!email || !password) {
        status.textContent = 'Please enter your email and password.';
        status.className = 'text-xs text-center font-bold text-rose-500';
        return;
    }

    status.textContent = 'Processing...';
    status.className = 'text-xs text-center font-bold text-slate-400';
    submitBtn.disabled = true;

    try {
        if (!client) {
            throw new Error('Authentication service unavailable. Please refresh the page.');
        }

        if (currentAuthView === 'login') {
            status.textContent = 'Signing in...';
            const { data, error } = await client.auth.signInWithPassword({ email, password });

            if (error) {
                // Friendly error messages
                if (error.message.toLowerCase().includes('invalid login credentials') ||
                    error.message.toLowerCase().includes('invalid credentials')) {
                    throw new Error('❌ Wrong email or password. Please try again.');
                } else if (error.message.toLowerCase().includes('email not confirmed')) {
                    // Auto-resend confirmation email
                    await client.auth.resend({ type: 'signup', email });
                    throw new Error('📧 Email not confirmed. We just resent the confirmation email — please check your inbox and click the link, then try signing in again.');
                } else {
                    throw new Error(error.message);
                }
            }

            status.textContent = 'Logged in! Loading...';
            await syncWithBackend(data.user.email, data.session);

        } else {
            // Registration
            const confirmPwd = document.getElementById('auth-confirm-password').value;
            if (password !== confirmPwd) {
                throw new Error('Passwords do not match!');
            }
            if (password.length < 6) {
                throw new Error('Password must be at least 6 characters.');
            }

            status.textContent = 'Creating account...';
            const { data, error } = await client.auth.signUp({ email, password });

            if (error) {
                if (error.message.toLowerCase().includes('already registered') ||
                    error.message.toLowerCase().includes('user already registered')) {
                    throw new Error('This email is already registered. Please sign in instead.');
                }
                throw new Error(error.message);
            }

            if (data.user && data.user.identities && data.user.identities.length === 0) {
                throw new Error('This email is already registered. Please sign in instead.');
            }

            // If we got a session, email confirmation is disabled — log in immediately
            if (data.session) {
                status.textContent = '✅ Account created! Logging you in...';
                status.className = 'text-xs text-center font-bold text-brand-500';
                await syncWithBackend(data.user.email, data.session);
            } else {
                // Email confirmation is required
                status.textContent = '✅ Account created! Please check your email and click the confirmation link, then sign in.';
                status.className = 'text-xs text-center font-bold text-brand-500';
            }
        }
    } catch (err) {
        console.error('Auth Error:', err);
        status.textContent = err.message || 'An unexpected error occurred.';
        status.className = 'text-xs text-center font-bold text-rose-500';
    } finally {
        submitBtn.disabled = false;
    }
}

async function syncWithBackend(email, session = null) {
    const status = document.getElementById('auth-status');
    let backendSuccess = false;

    try {
        const res = await fetch(`${API_BASE}/api/auth/supabase/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ email: email })
        });

        if (res.ok) {
            const data = await res.json();
            App.token = data.token;
            App.user = data;
            localStorage.setItem('cp_token', data.token);
            localStorage.setItem('cp_user', JSON.stringify(data));
            backendSuccess = true;
        }
    } catch (err) {
        console.warn("Backend API sync offline, using client session:", err);
    }

    if (!backendSuccess) {
        const client = getSupabase();
        const activeSession = session || (client ? (await client.auth.getSession())?.data?.session : null);
        const token = activeSession?.access_token || 'sb_static_session_token';
        const userObj = {
            id: activeSession?.user?.id || 1,
            email: email,
            fullName: activeSession?.user?.user_metadata?.full_name || email.split('@')[0],
            role: email.toLowerCase().includes('admin') ? 'ROLE_ADMIN' : 'ROLE_USER'
        };

        App.token = token;
        App.user = userObj;
        localStorage.setItem('cp_token', token);
        localStorage.setItem('cp_user', JSON.stringify(userObj));
    }

    updateAuthUI(true);
    closeAuthModal();
    showToast(`Welcome back! 🐾`, 'success');
    if (document.getElementById('landing-section')?.classList.contains('hidden') === false) {
        showSection('dashboard');
    }
}

// =============================================
// WEATHER & LOCATION
// =============================================
function detectLocation() {
    if (!navigator.geolocation) {
        showToast('Geolocation not supported by your browser.', 'error');
        return;
    }

    showToast('Detecting your location...', 'info');
    navigator.geolocation.getCurrentPosition(
        async (position) => {
            const { latitude, longitude } = position.coords;
            // Use reverse geocoding via Nominatim (free, no API key)
            try {
                const res = await fetch(`https://nominatim.openstreetmap.org/reverse?lat=${latitude}&lon=${longitude}&format=json`);
                const geo = await res.json();
                const city = geo.address?.city || geo.address?.town || geo.address?.state_district || 'Unknown';
                document.getElementById('search-location').value = city;
                performLocationSearch();
            } catch (e) {
                // Fallback: use coordinates as city
                document.getElementById('search-location').value = `${latitude.toFixed(2)},${longitude.toFixed(2)}`;
                performLocationSearch();
            }
        },
        () => {
            showToast('Could not detect location. Please enter manually.', 'error');
        }
    );
}

async function performLocationSearch() {
    const location = document.getElementById('search-location').value.trim();
    if (!location) {
        showToast('Please enter a city name.', 'error');
        return;
    }

    showToast(`Fetching weather for ${location}...`, 'info');

    try {
        const res = await fetch(`${API_BASE}/api/weather/current?location=${encodeURIComponent(location)}`);
        const weather = await res.json();

        if (res.ok) {
            App.currentWeather = weather;
            updateWeatherWidgets(weather);
            await loadRecommendations();
            showToast(`Weather loaded for ${weather.location} ✓`, 'success');
        } else {
            showToast('Could not fetch weather data.', 'error');
        }
    } catch (err) {
        showToast('Network error fetching weather.', 'error');
    }
}

function updateWeatherWidgets(weather) {
    setText('widget-location', weather.location || '—');
    setText('widget-climate', weather.climateType || '—');
    setText('widget-temp', parseFloat(weather.temperature).toFixed(1));
    setText('widget-season', weather.season || '—');
    setText('widget-altitude', `${weather.altitude}m`);
    setText('widget-humidity', `${weather.humidity}%`);
    setText('widget-rainfall', `${weather.rainfall} mm`);
    setText('widget-wind', `${weather.windSpeed} m/s`);
    setText('widget-uv', weather.uvIndex);
    setText('widget-aqi', weather.airQuality);
}

// =============================================
// DASHBOARD & ANIMAL RECOMMENDATIONS
// =============================================
async function loadDashboard() {
    // Default to Hyderabad if no weather loaded yet
    if (!App.currentWeather) {
        try {
            const res = await fetch(`${API_BASE}/api/weather/current?location=Hyderabad`);
            if (res.ok) {
                App.currentWeather = await res.json();
                updateWeatherWidgets(App.currentWeather);
            }
        } catch (e) { /* silent */ }
    }
    await loadRecommendations();
}

async function loadAllAnimals() {
    try {
        const res = await fetch(`${API_BASE}/api/animals`);
        if (res.ok) {
            App.allAnimals = await res.json();
        }
    } catch (e) { /* silent */ }
}

function getAnimalImageUrl(animal) {
    if (!animal) return 'https://placehold.co/600x400?text=Animal';

    const name = (animal.name || '').toLowerCase();
    const breed = (animal.breed || '').toLowerCase();
    const id = animal.id || 1;

    let category = null;
    let baseIndex = 0;

    if (name.includes('dog') || breed.includes('dog') || breed.includes('husky') || breed.includes('retriever') || breed.includes('beagle') || breed.includes('shepherd') || breed.includes('poodle') || breed.includes('rottweiler') || breed.includes('bulldog') || breed.includes('terrier') || breed.includes('hound') || breed.includes('pug') || breed.includes('mastiff') || breed.includes('corgi') || breed.includes('dalmatian') || breed.includes('boxer') || breed.includes('chihuahua') || breed.includes('doberman') || breed.includes('pinscher') || breed.includes('malamute') || breed.includes('collie') || breed.includes('spaniel') || breed.includes('shih tzu') || breed.includes('great dane') || breed.includes('st. bernard') || breed.includes('akita') || name.includes('indie') || name.includes('pariah') || breed.includes('gsd')) {
        category = 'dog';
        baseIndex = 7593;
    } else if (name.includes('cat') || breed.includes('cat') || breed.includes('persian') || breed.includes('coon') || breed.includes('siamese') || breed.includes('shorthair') || breed.includes('ragdoll') || breed.includes('bengal') || breed.includes('sphynx') || breed.includes('fold') || breed.includes('bobtail') || breed.includes('mau') || breed.includes('abyssinian') || breed.includes('birman')) {
        category = 'cat';
        baseIndex = 1603;
    } else if (name.includes('horse') || breed.includes('horse') || breed.includes('pony') || breed.includes('stallion') || breed.includes('mare') || breed.includes('thoroughbred') || breed.includes('mustang') || breed.includes('arabian') || breed.includes('clydesdale')) {
        category = 'horse';
        baseIndex = 13440;
    } else if (name.includes('cow') || name.includes('cattle') || breed.includes('cow') || breed.includes('sahiwal') || breed.includes('gir') || breed.includes('holstein') || breed.includes('jersey') || breed.includes('angus') || breed.includes('brahman') || breed.includes('zebu') || breed.includes('hereford')) {
        category = 'cow';
        baseIndex = 5795;
    } else if (name.includes('sheep') || name.includes('lamb') || breed.includes('sheep') || breed.includes('merino') || breed.includes('dorper') || breed.includes('ram') || breed.includes('gaddi') || breed.includes('suffolk')) {
        category = 'sheep';
        baseIndex = 16038;
    } else if (name.includes('elephant')) {
        category = 'elephant';
        baseIndex = 12403;
    } else if (name.includes('chicken') || name.includes('hen') || name.includes('rooster') || name.includes('fowl') || breed.includes('chicken') || breed.includes('aseel') || breed.includes('kadaknath') || breed.includes('broiler') || breed.includes('quail')) {
        category = 'chicken';
        baseIndex = 4965;
    } else if (name.includes('spider') || breed.includes('spider') || breed.includes('tarantula')) {
        category = 'spider';
        baseIndex = 17414;
    } else if (name.includes('squirrel')) {
        category = 'squirrel';
        baseIndex = 21754;
    } else if (name.includes('butterfly') || name.includes('moth')) {
        category = 'butterfly';
        baseIndex = 1;
    }

    if (category) {
        // Offset each animal by its unique ID so every animal gets a DIFFERENT image from the dataset
        const uniqueOffset = (id * 11) % 50;
        const fileNum = String(baseIndex + uniqueOffset).padStart(6, '0');
        return `/dataset-images/${category}/train_${fileNum}.jpg`;
    }

    // If animal does NOT match any category in Animals-10 dataset, display the name of the animal!
    return `https://placehold.co/600x400?text=${encodeURIComponent(animal.name || 'Animal')}`;
}

window.getAnimalImageUrl = getAnimalImageUrl;

async function loadRecommendations() {
    const container = document.getElementById('dashboard-animals-list');
    if (!container) return;

    // Priority: 1) search box text, 2) last weather location, 3) default
    const searchBox = document.getElementById('search-location');
    const location = (searchBox?.value?.trim()) || App.currentWeather?.location || 'Hyderabad';
    const filterCat = document.getElementById('filter-category')?.value || 'all';
    const minScore  = parseInt(document.getElementById('filter-min-score')?.value || '50', 10);

    // Show shimmer placeholders
    container.innerHTML = Array(6).fill(0).map(() => `
        <div class="shimmer h-72 rounded-3xl"></div>
    `).join('');

    let data;
    try {
        const params = new URLSearchParams({ location, minScore });
        if (filterCat !== 'all') params.append('category', filterCat);

        const res = await fetch(`${API_BASE}/api/recommendations/suitable?${params.toString()}`, {
            headers: App.token ? { Authorization: `Bearer ${App.token}` } : {}
        });

        if (res.ok) {
            data = await res.json();
        } else {
            throw new Error("Backend API non-OK");
        }
    } catch (err) {
        console.warn("Backend API unreachable, using client-side Climate Match Engine fallback:", err);
        data = getClientRecommendations(location, filterCat, minScore);
    }

    const results = (data.results || []).slice(0, 30);

    // Update weather widgets if available
    if (data.weather) {
        App.currentWeather = data.weather;
        updateWeatherWidgets(data.weather);
    }

    container.innerHTML = '';

    // Summary banner
    const weatherInfo = data.weather || {};
    const banner = document.createElement('div');
    banner.className = 'col-span-2 flex flex-col md:flex-row items-start md:items-center justify-between gap-3 p-4 rounded-2xl bg-gradient-to-r from-brand-500/10 to-blue-500/10 border border-brand-500/20';
    banner.innerHTML = `
        <div class="flex items-center space-x-3">
            <i class="fa-solid fa-location-dot text-brand-500 text-xl"></i>
            <div>
                <p class="font-bold text-sm">${data.location || location}</p>
                <p class="text-xs text-slate-500">${weatherInfo.climateType || ''} · ${weatherInfo.temperature ?? ''}°C · Humidity ${weatherInfo.humidity ?? ''}%</p>
            </div>
        </div>
        <div class="flex items-center gap-4">
            <span class="text-xs text-slate-500">
                <span class="font-bold text-brand-600">${data.suitableCount}</span> of ${data.totalAnimals} animals can survive here (≥${minScore}% match)
            </span>
            <span class="text-xs font-bold text-slate-400">Sorted by climate match ↓</span>
        </div>
    `;
    container.appendChild(banner);

    if (results.length === 0) {
        const noResult = document.createElement('div');
        noResult.className = 'col-span-2 text-center py-16 space-y-3';
        noResult.innerHTML = `
            <i class="fa-solid fa-temperature-arrow-down text-4xl text-slate-300"></i>
            <p class="font-bold text-slate-500">No animals can survive in this climate.</p>
            <p class="text-xs text-slate-400">Try lowering the minimum score slider, or search a different location.</p>
        `;
        container.appendChild(noResult);
        return;
    }

    results.forEach(({ animal, suitability }) => {
        const score = suitability?.score ?? 0;
        const scoreClass = getScoreClass(score);
        const scoreColor = getScoreColor(score);

        // Survival label
        let survivalBadge;
        if (score >= 90) {
            survivalBadge = '<span class="px-2 py-0.5 rounded-md text-[10px] font-bold bg-emerald-500 text-white">🟢 Thrives Here</span>';
        } else if (score >= 70) {
            survivalBadge = '<span class="px-2 py-0.5 rounded-md text-[10px] font-bold bg-yellow-500 text-white">🟡 Can Survive</span>';
        } else if (score >= 50) {
            survivalBadge = '<span class="px-2 py-0.5 rounded-md text-[10px] font-bold bg-orange-500 text-white">🟠 Needs Care</span>';
        } else {
            survivalBadge = '<span class="px-2 py-0.5 rounded-md text-[10px] font-bold bg-red-500 text-white">🔴 Cannot Survive</span>';
        }

        const card = document.createElement('div');
        card.className = 'animal-card bg-white border border-slate-100 dark:bg-slate-900 dark:border-slate-800 shadow-sm';
        card.innerHTML = `
            <div class="overflow-hidden relative">
                <img src="${getAnimalImageUrl(animal)}"
                     alt="${animal.name}" class="card-image"
                     referrerpolicy="no-referrer"
                     onerror="this.onerror=null; this.src='https://placehold.co/600x400?text=${encodeURIComponent(animal.name)}';">
                <div class="score-badge ${scoreClass}">${score}% · ${suitability?.category}</div>
            </div>
            <div class="p-5 space-y-3">
                <div class="flex items-start justify-between">
                    <div>
                        <h3 class="font-bold text-base">${animal.name}</h3>
                        <p class="text-xs text-slate-400 italic">${animal.scientificName || ''}</p>
                    </div>
                    <div class="flex flex-col items-end gap-1">
                        <span class="text-xs font-bold px-2 py-0.5 rounded-full bg-slate-100 dark:bg-slate-800 text-slate-500">${animal.category}</span>
                        ${survivalBadge}
                    </div>
                </div>
                <div>
                    <div class="flex justify-between text-xs mb-1">
                        <span class="font-semibold text-slate-500">Climate Match</span>
                        <span class="font-bold" style="color:${scoreColor}">${score}%</span>
                    </div>
                    <div class="progress-bar-track">
                        <div class="progress-bar-fill" style="width:0%;background:linear-gradient(90deg,${scoreColor},${scoreColor}aa)" data-target="${score}"></div>
                    </div>
                </div>
                <p class="text-xs text-slate-500 line-clamp-2">${suitability?.explanation || ''}</p>
                <div class="flex items-center justify-between pt-1">
                    <div class="flex space-x-2 text-xs text-slate-400">
                        <span><i class="fa-solid fa-temperature-half mr-1 text-brand-500"></i>${animal.tempMin}–${animal.tempMax}°C</span>
                        <span><i class="fa-solid fa-droplet mr-1 text-blue-400"></i>${animal.humidityMin}–${animal.humidityMax}%</span>
                    </div>
                    <button onclick="viewAnimalDetails(${animal.id}, '${encodeURIComponent(location)}')"
                            class="text-xs font-bold px-3 py-1.5 rounded-lg bg-brand-500/10 text-brand-600 hover:bg-brand-500 hover:text-white transition-colors">
                        Details <i class="fa-solid fa-arrow-right ml-1 text-[10px]"></i>
                    </button>
                </div>
            </div>
        `;
        container.appendChild(card);
    });

    // Animate progress bars
    requestAnimationFrame(() => {
        document.querySelectorAll('.progress-bar-fill[data-target]').forEach(bar => {
            setTimeout(() => { bar.style.width = bar.dataset.target + '%'; }, 100);
        });
    });
}

function getClientRecommendations(location, filterCat = 'all', minScore = 50) {
    let locKey = (location || 'telangana').toLowerCase().replace(/[^a-z&]/g, '');
    let w = DEMO_DATA[locKey];
    if (!w) {
        const match = Object.keys(DEMO_DATA).find(k => location.toLowerCase().includes(k) || DEMO_DATA[k].name.toLowerCase().includes(location.toLowerCase()));
        w = match ? DEMO_DATA[match] : DEMO_DATA['telangana'];
    }

    const animalKeys = Object.keys(DEMO_ANIMALS);
    const results = [];

    animalKeys.forEach(id => {
        const a = DEMO_ANIMALS[id];
        const score = calcScore(w, a);
        if (score >= minScore) {
            const meta = getScoreMeta(score);
            const explanation = buildDemoExplanation(a.name, locKey, w, a, score);

            let cat = 'Pet';
            if (['3','4','8','9','14','24','25','26'].includes(id)) cat = 'Livestock';
            else if (['13','27','28'].includes(id)) cat = 'Poultry';
            else if (['12','29'].includes(id)) cat = 'Exotic';

            if (filterCat === 'all' || filterCat.toLowerCase() === cat.toLowerCase()) {
                results.push({
                    animal: {
                        id: parseInt(id),
                        name: a.name,
                        category: cat,
                        scientificName: a.name,
                        tempMin: a.tempMin,
                        tempMax: a.tempMax,
                        humidityMin: a.humidityMin,
                        humidityMax: a.humidityMax,
                        rainfallMin: a.rainfallMin,
                        rainfallMax: a.rainfallMax,
                        altitudeMin: a.altitudeMin,
                        altitudeMax: a.altitudeMax
                    },
                    suitability: {
                        score: score,
                        category: meta.category,
                        explanation: explanation
                    }
                });
            }
        }
    });

    results.sort((a, b) => b.suitability.score - a.suitability.score);
    return {
        location: w.name,
        weather: {
            temperature: w.temp,
            humidity: w.humidity,
            rainfall: w.rainfall,
            altitude: w.altitude,
            climateType: 'Regional Subtropical Climate'
        },
        suitableCount: results.length,
        totalAnimals: animalKeys.length,
        results: results
    };
}


// =============================================
// ANIMAL DETAILS VIEW
// =============================================
async function viewAnimalDetails(animalId, encodedLocation) {
    showSection('details');
    const location = decodeURIComponent(encodedLocation);
    const container = document.getElementById('animal-details-content');
    container.innerHTML = `<div class="flex justify-center py-20"><div class="loading-dots"><span></span><span></span><span></span></div></div>`;

    let detail = null;
    let rec = null;

    try {
        const [detailRes, recRes] = await Promise.all([
            fetch(`${API_BASE}/api/animals/${animalId}`),
            fetch(`${API_BASE}/api/recommendations/calculate?animalId=${animalId}&location=${encodeURIComponent(location)}`, {
                headers: App.token ? { Authorization: `Bearer ${App.token}` } : {}
            })
        ]);

        if (detailRes.ok) detail = await detailRes.json();
        if (recRes.ok) rec = await recRes.json();
    } catch (e) {
        console.warn("Backend API unreachable for animal details, using client data engine:", e);
    }

    // Fallback if backend API is offline/static
    if (!detail || !detail.animal) {
        const key = String(animalId);
        const aData = DEMO_ANIMALS[key] || DEMO_ANIMALS['1'];
        let locKey = (location || 'telangana').toLowerCase().replace(/[^a-z&]/g, '');
        let wData = DEMO_DATA[locKey] || DEMO_DATA['telangana'];
        const calc = calcScore(wData, aData);
        const meta = getScoreMeta(calc);
        const exp = buildDemoExplanation(aData.name, locKey, wData, aData, calc);

        detail = {
            animal: {
                id: animalId,
                name: aData.name,
                category: 'Pet',
                scientificName: aData.name,
                habitat: 'Adapted Domestic & Regional Habitat',
                nativeRegion: 'India & Regional Zones',
                lifespan: '10–15 years',
                tempMin: aData.tempMin,
                tempMax: aData.tempMax,
                humidityMin: aData.humidityMin,
                humidityMax: aData.humidityMax,
                rainfallMin: aData.rainfallMin,
                rainfallMax: aData.rainfallMax,
                altitudeMin: aData.altitudeMin,
                altitudeMax: aData.altitudeMax,
                food: 'Balanced species-specific diet and clean freshwater.',
                waterRequirement: 'High',
                shelterRequirement: 'Covered temperature-regulated shelter.',
                exerciseLevel: 'Medium',
                groomingLevel: 'Regular',
                maintenanceCost: 45.00
            },
            diseases: [],
            vaccinations: []
        };

        rec = {
            suitability: {
                score: calc,
                category: meta.category,
                explanation: exp,
                reasons: [exp],
                breakdown: { temperatureScore: calc, humidityScore: calc, rainfallScore: calc, altitudeScore: calc }
            },
            weather: {
                temperature: wData.temp,
                humidity: wData.humidity,
                rainfall: wData.rainfall,
                altitude: wData.altitude
            }
        };
    }

    const animal = detail.animal;
    const diseases = detail.diseases || [];
    const vaccinations = detail.vaccinations || [];
    const suitability = rec?.suitability;
    const weather = rec?.weather;

    const score = suitability?.score ?? 0;
    const scoreColor = getScoreColor(score);
    const scoreEmoji = getScoreEmoji(score);

        // Check if user has favorited this animal
        let isFav = false;
        if (App.token) {
            try {
                const favRes = await fetch(`${API_BASE}/api/favorites/${animalId}/check`, {
                    headers: { Authorization: `Bearer ${App.token}` }
                });
                if (favRes.ok) {
                    const favData = await favRes.json();
                    isFav = favData.isFavorite;
                }
            } catch (e) { /* silent */ }
        }

        container.innerHTML = `
            <!-- Animal Header -->
            <div class="grid md:grid-cols-2 gap-8">
                <div class="rounded-3xl overflow-hidden shadow-xl aspect-[4/3]">
                    <img src="${getAnimalImageUrl(animal)}"
                         alt="${animal.name}" class="w-full h-full object-cover"
                         onerror="this.onerror=null; this.src='https://placehold.co/600x400?text=${encodeURIComponent(animal.name)}';">
                </div>
                <div class="space-y-6 flex flex-col justify-center">
                    <div>
                        <span class="text-xs font-bold px-3 py-1 rounded-full bg-brand-500/10 text-brand-600">${animal.category}</span>
                        <h1 class="text-3xl font-black font-outfit mt-3">${animal.name}</h1>
                        <p class="text-slate-500 italic text-sm mt-1">${animal.scientificName || ''}</p>
                    </div>

                    <!-- Score Ring Display -->
                    <div class="flex items-center space-x-6">
                        <div class="relative w-28 h-28 flex-shrink-0">
                            <svg class="w-full h-full" viewBox="0 0 100 100">
                                <circle cx="50" cy="50" r="42" fill="none" stroke="#e2e8f0" stroke-width="8"/>
                                <circle cx="50" cy="50" r="42" fill="none"
                                        stroke="${scoreColor}" stroke-width="8"
                                        stroke-dasharray="${(2 * Math.PI * 42 * score / 100).toFixed(1)} ${(2 * Math.PI * 42).toFixed(1)}"
                                        stroke-linecap="round"
                                        transform="rotate(-90 50 50)"
                                        style="transition: stroke-dasharray 1.2s ease"/>
                            </svg>
                            <div class="absolute inset-0 flex flex-col items-center justify-center">
                                <span class="text-2xl font-black font-outfit" style="color:${scoreColor}">${score}%</span>
                                <span class="text-[9px] font-bold text-slate-400 uppercase tracking-wider">Match</span>
                            </div>
                        </div>
                        <div class="space-y-1">
                            <p class="font-bold text-lg">${scoreEmoji} ${suitability?.category || 'Unknown'}</p>
                            <p class="text-sm text-slate-500">${animal.habitat || ''}</p>
                            <p class="text-xs text-slate-400">Native: ${animal.nativeRegion || '—'} | Lifespan: ${animal.lifespan || '—'}</p>
                        </div>
                    </div>

                    <div class="flex flex-wrap gap-2">
                        <button onclick="toggleFavorite(${animal.id}, this)"
                                class="px-4 py-2 rounded-xl border ${isFav ? 'border-rose-200 bg-rose-50 text-rose-500' : 'border-slate-200 dark:border-slate-800'} text-sm font-semibold hover:scale-95 transition-all flex items-center gap-2">
                            <i class="fa-${isFav ? 'solid' : 'regular'} fa-heart"></i>
                            ${isFav ? 'Saved' : 'Save Favorite'}
                        </button>
                        <button onclick="downloadReport(${animal.id}, '${encodeURIComponent(location)}')"
                                class="px-4 py-2 rounded-xl bg-gradient-to-r from-brand-600 to-blue-500 text-white text-sm font-bold shadow-md hover:shadow-lg active:scale-95 transition-all flex items-center gap-2">
                            <i class="fa-solid fa-file-pdf"></i> Download PDF
                        </button>
                    </div>
                </div>
            </div>

            <!-- Suitability Analysis Card -->
            <div class="p-6 rounded-3xl bg-slate-900 text-white shadow-xl space-y-6 relative overflow-hidden">
                <div class="absolute -right-8 -bottom-8 w-32 h-32 rounded-full opacity-20" style="background:${scoreColor};filter:blur(40px)"></div>
                <h2 class="text-xl font-bold font-outfit">Climate Compatibility Analysis</h2>

                <div class="grid md:grid-cols-2 gap-6">
                    <div class="space-y-4">
                        <p class="text-sm text-slate-300">${suitability?.explanation || 'Run a search to see climate compatibility.'}</p>
                        <div class="space-y-2">
                            ${(suitability?.reasons || []).map(r => `
                                <div class="flex items-start space-x-2 text-xs text-slate-300">
                                    <i class="fa-solid fa-circle-dot text-brand-400 mt-0.5 flex-shrink-0"></i>
                                    <span>${r}</span>
                                </div>`).join('')}
                        </div>
                    </div>

                    <!-- Breakdown scores -->
                    <div class="space-y-3">
                        <h3 class="font-bold text-sm text-slate-300 uppercase tracking-wider">Score Breakdown</h3>
                        ${buildBreakdownBars(suitability?.breakdown)}
                    </div>
                </div>

                ${weather ? `
                <div class="grid grid-cols-4 gap-3 pt-4 border-t border-slate-800">
                    <div class="text-center"><div class="text-xl font-bold text-brand-400">${weather.temperature}°C</div><div class="text-xs text-slate-400">Temperature</div></div>
                    <div class="text-center"><div class="text-xl font-bold text-blue-400">${weather.humidity}%</div><div class="text-xs text-slate-400">Humidity</div></div>
                    <div class="text-center"><div class="text-xl font-bold text-cyan-400">${weather.rainfall}mm</div><div class="text-xs text-slate-400">Rainfall</div></div>
                    <div class="text-center"><div class="text-xl font-bold text-amber-400">${weather.altitude}m</div><div class="text-xs text-slate-400">Altitude</div></div>
                </div>` : ''}
            </div>

            <!-- Care Guide Grid -->
            <div class="grid md:grid-cols-3 gap-6">
                ${buildCareCard('fa-bowl-food', 'text-amber-500', 'bg-amber-500/10', 'Diet & Nutrition', animal.food || 'Balanced commercial diet')}
                ${buildCareCard('fa-droplet', 'text-blue-500', 'bg-blue-500/10', 'Water Requirements', animal.waterRequirement || 'Fresh water daily')}
                ${buildCareCard('fa-house', 'text-violet-500', 'bg-violet-500/10', 'Shelter Needs', animal.shelterRequirement || 'Covered shelter required')}
                ${buildCareCard('fa-dumbbell', 'text-brand-600', 'bg-brand-500/10', 'Exercise Level', `${animal.exerciseLevel || 'Medium'} intensity exercise required`)}
                ${buildCareCard('fa-scissors', 'text-pink-500', 'bg-pink-500/10', 'Grooming Level', `${animal.groomingLevel || 'Medium'} grooming frequency required`)}
                ${buildCareCard('fa-indian-rupee-sign', 'text-slate-500', 'bg-slate-500/10', 'Monthly Maintenance', animal.maintenanceCost ? `~$${animal.maintenanceCost}/month estimated` : 'Moderate cost')}
            </div>

            <!-- Climate Preference Thresholds -->
            <div class="p-6 rounded-3xl bg-white border border-slate-100 dark:bg-slate-900 dark:border-slate-800 shadow-xl space-y-6">
                <h2 class="text-xl font-bold font-outfit">Native Climate Thresholds</h2>
                <div class="grid sm:grid-cols-2 md:grid-cols-4 gap-4">
                    ${buildThresholdTag('fa-temperature-half', 'text-brand-600', 'Temperature', `${animal.tempMin}°C – ${animal.tempMax}°C`)}
                    ${buildThresholdTag('fa-droplet', 'text-blue-500', 'Humidity', `${animal.humidityMin}% – ${animal.humidityMax}%`)}
                    ${buildThresholdTag('fa-cloud-showers-heavy', 'text-cyan-500', 'Rainfall', `${animal.rainfallMin}–${animal.rainfallMax} mm`)}
                    ${buildThresholdTag('fa-mountain', 'text-slate-500', 'Altitude', `${animal.altitudeMin}–${animal.altitudeMax} m`)}
                </div>
            </div>

            <!-- Diseases & Vaccinations -->
            <div class="grid md:grid-cols-2 gap-8">
                ${diseases.length > 0 ? `
                <div class="p-6 rounded-3xl bg-white border border-slate-100 dark:bg-slate-900 dark:border-slate-800 shadow-xl space-y-4">
                    <h2 class="text-xl font-bold font-outfit flex items-center gap-2"><i class="fa-solid fa-virus text-rose-400"></i> Common Diseases</h2>
                    <div class="space-y-4">
                        ${diseases.map(d => `
                        <div class="p-4 rounded-2xl bg-rose-50 dark:bg-rose-950/20 border border-rose-100 dark:border-rose-900/30">
                            <h4 class="font-bold text-sm text-rose-700 dark:text-rose-400">${d.name}</h4>
                            <p class="text-xs text-slate-600 dark:text-slate-400 mt-1">${d.description || ''}</p>
                            <div class="grid grid-cols-2 gap-2 mt-2 text-xs">
                                <div><span class="font-bold text-slate-500">Symptoms:</span> ${d.symptoms || '—'}</div>
                                <div><span class="font-bold text-slate-500">Prevention:</span> ${d.prevention || '—'}</div>
                            </div>
                        </div>`).join('')}
                    </div>
                </div>` : ''}

                ${vaccinations.length > 0 ? `
                <div class="p-6 rounded-3xl bg-white border border-slate-100 dark:bg-slate-900 dark:border-slate-800 shadow-xl space-y-4">
                    <h2 class="text-xl font-bold font-outfit flex items-center gap-2"><i class="fa-solid fa-syringe text-brand-500"></i> Vaccination Schedule</h2>
                    <div class="space-y-3">
                        ${vaccinations.map(v => `
                        <div class="flex items-start space-x-3 p-3 rounded-xl bg-brand-50 dark:bg-brand-950/10 border border-brand-100 dark:border-brand-900/20">
                            <div class="w-8 h-8 rounded-lg bg-brand-500/20 flex items-center justify-center text-brand-600 flex-shrink-0"><i class="fa-solid fa-check text-xs"></i></div>
                            <div>
                                <p class="font-bold text-xs">${v.name}</p>
                                <p class="text-[10px] text-slate-500">At ${v.scheduleWeeks} weeks • ${v.importance}</p>
                                <p class="text-[10px] text-slate-400 mt-0.5">${v.description || ''}</p>
                            </div>
                        </div>`).join('')}
                    </div>
                </div>` : ''}
            </div>
        `;
    } catch (e) {
        container.innerHTML = `<div class="text-center py-20 text-slate-400"><i class="fa-solid fa-triangle-exclamation text-2xl text-amber-400 mb-3"></i><p>Error loading details: ${e.message}</p></div>`;
    }
}

function buildBreakdownBars(breakdown) {
    if (!breakdown) return '<p class="text-slate-400 text-xs">No breakdown available.</p>';
    const items = [
        { key: 'temperatureScore', label: 'Temperature (40%)', icon: 'fa-temperature-half' },
        { key: 'humidityScore', label: 'Humidity (25%)', icon: 'fa-droplet' },
        { key: 'rainfallScore', label: 'Rainfall (20%)', icon: 'fa-cloud-showers-heavy' },
        { key: 'altitudeScore', label: 'Altitude (15%)', icon: 'fa-mountain' },
    ];
    return items.map(item => {
        const score = breakdown[item.key] ?? 0;
        const color = getScoreColor(score);
        return `
            <div class="space-y-1">
                <div class="flex justify-between text-xs">
                    <span class="text-slate-300"><i class="fa-solid ${item.icon} mr-1.5"></i>${item.label}</span>
                    <span class="font-bold" style="color:${color}">${score}%</span>
                </div>
                <div class="h-1.5 bg-slate-700 rounded-full overflow-hidden">
                    <div class="h-full rounded-full transition-all duration-1000" style="width:${score}%;background:${color}"></div>
                </div>
            </div>`;
    }).join('');
}

function buildCareCard(icon, iconColor, iconBg, title, content) {
    return `
        <div class="p-5 rounded-2xl bg-white border border-slate-100 dark:bg-slate-900 dark:border-slate-800 shadow-sm space-y-3">
            <div class="w-10 h-10 rounded-xl ${iconBg} flex items-center justify-center ${iconColor}">
                <i class="fa-solid ${icon}"></i>
            </div>
            <h3 class="font-bold text-sm">${title}</h3>
            <p class="text-xs text-slate-500 dark:text-slate-400">${content}</p>
        </div>`;
}

function buildThresholdTag(icon, color, label, value) {
    return `
        <div class="p-4 rounded-2xl bg-slate-50 dark:bg-slate-800/50 border border-slate-100 dark:border-slate-800 flex items-center space-x-3">
            <i class="fa-solid ${icon} ${color} text-lg"></i>
            <div>
                <p class="text-xs font-bold text-slate-400 uppercase tracking-wider">${label}</p>
                <p class="font-bold text-sm">${value}</p>
            </div>
        </div>`;
}

// =============================================
// FAVORITES
// =============================================
async function toggleFavorite(animalId, btn) {
    if (!App.token) {
        openAuthModal();
        showToast('Please login to save favorites.', 'info');
        return;
    }

    const isSaved = btn.querySelector('i').classList.contains('fa-solid');
    const method = isSaved ? 'DELETE' : 'POST';

    try {
        const res = await fetch(`${API_BASE}/api/favorites/${animalId}`, {
            method,
            headers: { Authorization: `Bearer ${App.token}` }
        });

        if (res.ok) {
            if (isSaved) {
                btn.innerHTML = '<i class="fa-regular fa-heart"></i> Save Favorite';
                btn.className = btn.className.replace('border-rose-200 bg-rose-50 text-rose-500', 'border-slate-200 dark:border-slate-800');
                showToast('Removed from favorites.', 'info');
            } else {
                btn.innerHTML = '<i class="fa-solid fa-heart"></i> Saved';
                btn.className += ' border-rose-200 bg-rose-50 text-rose-500';
                showToast('Added to favorites! 💚', 'success');
            }
        }
    } catch (e) {
        showToast('Error updating favorites.', 'error');
    }
}

// =============================================
// PDF DOWNLOAD
// =============================================
async function downloadReport(animalId, encodedLocation) {
    const location = decodeURIComponent(encodedLocation);
    showToast('Generating PDF report...', 'info');

    try {
        const res = await fetch(`${API_BASE}/api/reports/download?animalId=${animalId}&location=${encodeURIComponent(location)}`, {
            headers: App.token ? { Authorization: `Bearer ${App.token}` } : {}
        });

        if (res.ok) {
            const blob = await res.blob();
            const url = URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = `suitability_report_${animalId}.pdf`;
            a.click();
            URL.revokeObjectURL(url);
            showToast('PDF report downloaded! 📄', 'success');
        } else {
            showToast('Error generating PDF report.', 'error');
        }
    } catch (e) {
        showToast('Network error generating report.', 'error');
    }
}

// =============================================
// COMPARE MODULE
// =============================================
function loadCompareSelector() {
    const container = document.getElementById('compare-selector-list');
    if (!container) return;

    container.innerHTML = '';
    App.allAnimals.forEach(animal => {
        const label = document.createElement('label');
        label.className = 'flex items-center space-x-2 px-4 py-2 rounded-xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 cursor-pointer hover:bg-slate-50 dark:hover:bg-slate-800 transition-colors';
        label.innerHTML = `
            <input type="checkbox" value="${animal.id}" class="compare-check rounded accent-emerald-500">
            <span class="font-semibold text-sm">${animal.name}</span>
            <span class="text-xs text-slate-400">${animal.category}</span>
        `;
        container.appendChild(label);
    });
}

async function performComparison() {
    const checks = document.querySelectorAll('.compare-check:checked');
    if (checks.length < 2) {
        showToast('Please select at least 2 animals to compare.', 'error');
        return;
    }

    const ids = Array.from(checks).map(c => c.value).join(',');
    const location = document.getElementById('compare-location').value.trim() || 'Hyderabad';

    showToast('Running comparison...', 'info');

    try {
        const [compRes, weatherRes] = await Promise.all([
            fetch(`${API_BASE}/api/animals/compare?ids=${ids}`),
            fetch(`${API_BASE}/api/weather/current?location=${encodeURIComponent(location)}`)
        ]);

        const animals = await compRes.json();
        const weather = weatherRes.ok ? await weatherRes.json() : null;

        // Calculate suitability for each
        const suites = await Promise.all(animals.map(async item => {
            try {
                const res = await fetch(`${API_BASE}/api/recommendations/calculate?animalId=${item.animal.id}&location=${encodeURIComponent(location)}`,
                    { headers: App.token ? { Authorization: `Bearer ${App.token}` } : {} });
                return res.ok ? (await res.json()).suitability : null;
            } catch (e) { return null; }
        }));

        buildCompareTable(animals, suites);
    } catch (e) {
        showToast('Error performing comparison: ' + e.message, 'error');
    }
}

function buildCompareTable(animals, suites) {
    const head = document.getElementById('compare-table-head');
    const body = document.getElementById('compare-table-body');

    // Headers
    head.innerHTML = `<th class="p-4 font-bold text-slate-600 dark:text-slate-300 text-xs uppercase tracking-wider">Attribute</th>`;
    animals.forEach(item => {
        head.innerHTML += `<th class="p-4 font-bold text-slate-600 dark:text-slate-300">${item.animal.name}</th>`;
    });

    const rows = [
        { label: '🌡️ Climate Match Score', fn: (a, s) => s ? `<span class="font-black text-lg" style="color:${getScoreColor(s.score)}">${s.score}%</span><br><span class="text-xs">${s.category}</span>` : '—' },
        { label: '📂 Category', fn: (a) => a.category },
        { label: '🐾 Breed', fn: (a) => a.breed || '—' },
        { label: '⏳ Lifespan', fn: (a) => a.lifespan || '—' },
        { label: '🌡 Temp Range', fn: (a) => `${a.tempMin}°C – ${a.tempMax}°C` },
        { label: '💧 Humidity Range', fn: (a) => `${a.humidityMin}% – ${a.humidityMax}%` },
        { label: '🌧 Rainfall Range', fn: (a) => `${a.rainfallMin}–${a.rainfallMax} mm` },
        { label: '⛰️ Altitude Range', fn: (a) => `${a.altitudeMin}–${a.altitudeMax} m` },
        { label: '🏋️ Exercise Level', fn: (a) => a.exerciseLevel || '—' },
        { label: '✂️ Grooming Level', fn: (a) => a.groomingLevel || '—' },
        { label: '💰 Monthly Cost', fn: (a) => a.maintenanceCost ? `$${a.maintenanceCost}` : '—' },
    ];

    body.innerHTML = '';
    rows.forEach(row => {
        const tr = document.createElement('tr');
        tr.innerHTML = `<td class="p-4 font-semibold text-xs text-slate-600 dark:text-slate-300 bg-slate-50 dark:bg-slate-900/50">${row.label}</td>`;
        animals.forEach((item, i) => {
            const s = suites[i];
            tr.innerHTML += `<td class="p-4 text-sm">${row.fn(item.animal, s)}</td>`;
        });
        body.appendChild(tr);
    });

    showToast('Comparison complete ✓', 'success');
}

// =============================================
// DEMO ENGINE (Landing Page)
// =============================================
const DEMO_DATA = {
    andhra:       { name: 'Andhra Pradesh (Visakhapatnam)', temp: 33.5, humidity: 80, rainfall: 1100, altitude: 15 },
    arunachal:    { name: 'Arunachal Pradesh (Itanagar)',   temp: 22.0, humidity: 75, rainfall: 2500, altitude: 440 },
    assam:        { name: 'Assam (Guwahati)',               temp: 29.5, humidity: 84, rainfall: 1700, altitude: 55 },
    bihar:        { name: 'Bihar (Patna)',                  temp: 32.0, humidity: 70, rainfall: 1150, altitude: 53 },
    chhattisgarh: { name: 'Chhattisgarh (Raipur)',          temp: 34.5, humidity: 55, rainfall: 1300, altitude: 298 },
    delhi:        { name: 'Delhi NCR',                      temp: 37.8, humidity: 35, rainfall: 700,  altitude: 216 },
    goa:          { name: 'Goa (Panaji)',                   temp: 31.0, humidity: 86, rainfall: 2900, altitude: 10 },
    gujarat:      { name: 'Gujarat (Ahmedabad)',            temp: 36.0, humidity: 40, rainfall: 750,  altitude: 53 },
    haryana:      { name: 'Haryana (Gurugram)',             temp: 36.5, humidity: 45, rainfall: 600,  altitude: 217 },
    himachal:     { name: 'Himachal Pradesh (Shimla)',      temp: 14.0, humidity: 65, rainfall: 1480, altitude: 2276 },
    'j&k':        { name: 'Jammu & Kashmir (Srinagar)',     temp: 12.0, humidity: 70, rainfall: 710,  altitude: 1585 },
    jharkhand:    { name: 'Jharkhand (Ranchi)',             temp: 29.0, humidity: 65, rainfall: 1400, altitude: 651 },
    karnataka:    { name: 'Karnataka (Bengaluru)',          temp: 26.0, humidity: 60, rainfall: 970,  altitude: 920 },
    kerala:       { name: 'Kerala (Kochi)',                 temp: 30.5, humidity: 88, rainfall: 3000, altitude: 2 },
    ladakh:       { name: 'Ladakh (Leh)',                   temp: 5.0,  humidity: 30, rainfall: 100,  altitude: 3500 },
    mp:           { name: 'Madhya Pradesh (Bhopal)',        temp: 33.0, humidity: 50, rainfall: 1120, altitude: 527 },
    maharashtra:  { name: 'Maharashtra (Mumbai)',           temp: 31.5, humidity: 85, rainfall: 2200, altitude: 14 },
    manipur:      { name: 'Manipur (Imphal)',               temp: 24.0, humidity: 75, rainfall: 1400, altitude: 786 },
    meghalaya:    { name: 'Meghalaya (Shillong)',           temp: 18.0, humidity: 85, rainfall: 3500, altitude: 1525 },
    mizoram:      { name: 'Mizoram (Aizawl)',               temp: 22.5, humidity: 80, rainfall: 2100, altitude: 1132 },
    nagaland:     { name: 'Nagaland (Kohima)',              temp: 20.0, humidity: 78, rainfall: 1800, altitude: 1444 },
    odisha:       { name: 'Odisha (Bhubaneswar)',           temp: 33.5, humidity: 82, rainfall: 1500, altitude: 45 },
    punjab:       { name: 'Punjab (Ludhiana)',              temp: 35.0, humidity: 50, rainfall: 700,  altitude: 244 },
    rajasthan:    { name: 'Rajasthan (Jaipur)',             temp: 36.5, humidity: 30, rainfall: 520,  altitude: 430 },
    sikkim:       { name: 'Sikkim (Gangtok)',               temp: 13.5, humidity: 82, rainfall: 3200, altitude: 1650 },
    tn:           { name: 'Tamil Nadu (Chennai)',           temp: 34.0, humidity: 82, rainfall: 1400, altitude: 6 },
    telangana:    { name: 'Telangana (Hyderabad)',          temp: 32.5, humidity: 45, rainfall: 812,  altitude: 542 },
    tripura:      { name: 'Tripura (Agartala)',             temp: 30.0, humidity: 82, rainfall: 2200, altitude: 15 },
    up:           { name: 'Uttar Pradesh (Lucknow)',        temp: 33.0, humidity: 60, rainfall: 900,  altitude: 123 },
    uttarakhand:  { name: 'Uttarakhand (Dehradun)',         temp: 25.0, humidity: 70, rainfall: 2000, altitude: 640 },
    wb:           { name: 'West Bengal (Kolkata)',          temp: 33.0, humidity: 80, rainfall: 1600, altitude: 9 },
};

const DEMO_ANIMALS = {
    '1':  { name: 'Siberian Husky',        tempMin: -25, tempMax: 20,  humidityMin: 30, humidityMax: 65, rainfallMin: 200, rainfallMax: 800,  altitudeMin: 0,    altitudeMax: 2500 },
    '2':  { name: 'Golden Retriever',      tempMin: -5,  tempMax: 28,  humidityMin: 40, humidityMax: 75, rainfallMin: 400, rainfallMax: 1500, altitudeMin: 0,    altitudeMax: 1800 },
    '3':  { name: 'Camel (Dromedary)',     tempMin: 15,  tempMax: 50,  humidityMin: 10, humidityMax: 45, rainfallMin: 50,  rainfallMax: 450,  altitudeMin: 0,    altitudeMax: 1200 },
    '4':  { name: 'Alpaca',                tempMin: -15, tempMax: 22,  humidityMin: 20, humidityMax: 60, rainfallMin: 300, rainfallMax: 1000, altitudeMin: 1000, altitudeMax: 4500 },
    '5':  { name: 'Persian Cat',           tempMin: 15,  tempMax: 26,  humidityMin: 40, humidityMax: 65, rainfallMin: 200, rainfallMax: 1200, altitudeMin: 0,    altitudeMax: 2000 },
    '6':  { name: 'Angora Rabbit',         tempMin: 8,   tempMax: 22,  humidityMin: 40, humidityMax: 65, rainfallMin: 200, rainfallMax: 1000, altitudeMin: 0,    altitudeMax: 1500 },
    '7':  { name: 'Indian Pariah Dog',     tempMin: 8,   tempMax: 42,  humidityMin: 30, humidityMax: 90, rainfallMin: 400, rainfallMax: 2000, altitudeMin: 0,    altitudeMax: 2000 },
    '8':  { name: 'Murrah Buffalo',        tempMin: 10,  tempMax: 40,  humidityMin: 50, humidityMax: 90, rainfallMin: 800, rainfallMax: 2500, altitudeMin: 0,    altitudeMax: 600 },
    '9':  { name: 'Sahiwal Cow',           tempMin: 8,   tempMax: 45,  humidityMin: 30, humidityMax: 80, rainfallMin: 300, rainfallMax: 1800, altitudeMin: 0,    altitudeMax: 900 },
    '10': { name: 'German Shepherd',       tempMin: -10, tempMax: 30,  humidityMin: 35, humidityMax: 75, rainfallMin: 400, rainfallMax: 1600, altitudeMin: 0,    altitudeMax: 2500 },
    '11': { name: 'Bengal Cat',            tempMin: 10,  tempMax: 34,  humidityMin: 40, humidityMax: 80, rainfallMin: 600, rainfallMax: 2500, altitudeMin: 0,    altitudeMax: 1500 },
    '12': { name: 'Green Iguana',          tempMin: 24,  tempMax: 40,  humidityMin: 60, humidityMax: 90, rainfallMin: 1500, rainfallMax: 4000, altitudeMin: 0,    altitudeMax: 1000 },
    '13': { name: 'Aseel Chicken',         tempMin: 12,  tempMax: 44,  humidityMin: 30, humidityMax: 80, rainfallMin: 400, rainfallMax: 2000, altitudeMin: 0,    altitudeMax: 800 },
    '14': { name: 'Himalayan Sheep',       tempMin: -20, tempMax: 20,  humidityMin: 30, humidityMax: 70, rainfallMin: 400, rainfallMax: 1500, altitudeMin: 500,  altitudeMax: 5000 },
    '15': { name: 'Poodle',                tempMin: 5,   tempMax: 30,  humidityMin: 40, humidityMax: 70, rainfallMin: 300, rainfallMax: 1500, altitudeMin: 0,    altitudeMax: 2000 },
    '16': { name: 'Beagle',                tempMin: -2,  tempMax: 30,  humidityMin: 35, humidityMax: 75, rainfallMin: 350, rainfallMax: 1500, altitudeMin: 0,    altitudeMax: 1800 },
    '17': { name: 'Pug',                   tempMin: 18,  tempMax: 26,  humidityMin: 40, humidityMax: 60, rainfallMin: 300, rainfallMax: 1200, altitudeMin: 0,    altitudeMax: 1500 },
    '18': { name: 'Rottweiler',            tempMin: -5,  tempMax: 28,  humidityMin: 35, humidityMax: 70, rainfallMin: 400, rainfallMax: 1500, altitudeMin: 0,    altitudeMax: 2000 },
    '19': { name: 'Boxer',                 tempMin: 10,  tempMax: 28,  humidityMin: 35, humidityMax: 65, rainfallMin: 350, rainfallMax: 1400, altitudeMin: 0,    altitudeMax: 1800 },
    '20': { name: 'Shih Tzu',              tempMin: 15,  tempMax: 26,  humidityMin: 40, humidityMax: 65, rainfallMin: 300, rainfallMax: 1200, altitudeMin: 0,    altitudeMax: 1500 },
    '21': { name: 'Siamese Cat',           tempMin: 18,  tempMax: 32,  humidityMin: 35, humidityMax: 75, rainfallMin: 400, rainfallMax: 1800, altitudeMin: 0,    altitudeMax: 1500 },
    '22': { name: 'Maine Coon',            tempMin: -15, tempMax: 24,  humidityMin: 35, humidityMax: 70, rainfallMin: 400, rainfallMax: 1600, altitudeMin: 0,    altitudeMax: 2200 },
    '23': { name: 'Guinea Pig',            tempMin: 16,  tempMax: 24,  humidityMin: 40, humidityMax: 70, rainfallMin: 300, rainfallMax: 1200, altitudeMin: 0,    altitudeMax: 1800 },
    '24': { name: 'Gir Cow',               tempMin: 10,  tempMax: 46,  humidityMin: 25, humidityMax: 85, rainfallMin: 300, rainfallMax: 2000, altitudeMin: 0,    altitudeMax: 1000 },
    '25': { name: 'Jersey Cow',            tempMin: 0,   tempMax: 26,  humidityMin: 40, humidityMax: 75, rainfallMin: 500, rainfallMax: 1600, altitudeMin: 0,    altitudeMax: 1500 },
    '26': { name: 'Merino Sheep',          tempMin: -10, tempMax: 24,  humidityMin: 30, humidityMax: 65, rainfallMin: 300, rainfallMax: 1000, altitudeMin: 0,    altitudeMax: 2500 },
    '27': { name: 'Kadaknath Chicken',     tempMin: 10,  tempMax: 44,  humidityMin: 30, humidityMax: 85, rainfallMin: 400, rainfallMax: 2000, altitudeMin: 0,    altitudeMax: 1000 },
    '28': { name: 'Emu',                   tempMin: 5,   tempMax: 42,  humidityMin: 20, humidityMax: 80, rainfallMin: 200, rainfallMax: 1500, altitudeMin: 0,    altitudeMax: 1200 },
    '29': { name: 'Indian Star Tortoise',  tempMin: 22,  tempMax: 42,  humidityMin: 20, humidityMax: 60, rainfallMin: 200, rainfallMax: 1000, altitudeMin: 0,    altitudeMax: 800 },
    '30': { name: 'Goldfish',              tempMin: 10,  tempMax: 24,  humidityMin: 0,  humidityMax: 100, rainfallMin: 0,   rainfallMax: 9999, altitudeMin: 0,    altitudeMax: 3000 },
};

function runDemoEngine() {
    const city = document.getElementById('demo-city')?.value || 'chennai';
    const animalKey = document.getElementById('demo-animal')?.value || '1';
    const w = DEMO_DATA[city];
    const a = DEMO_ANIMALS[animalKey];
    if (!w || !a) return;

    const score = calcScore(w, a);
    const { category, color } = getScoreMeta(score);

    const scorEl = document.getElementById('demo-score');
    const catEl = document.getElementById('demo-badge');
    const expEl = document.getElementById('demo-explanation');

    if (scorEl) { scorEl.textContent = `${score}%`; scorEl.style.color = color; }
    if (catEl) { catEl.textContent = category; catEl.style.background = `${color}22`; catEl.style.color = color; }
    if (expEl) expEl.textContent = buildDemoExplanation(a.name, city, w, a, score);
}

function calcScore(w, a) {
    const ts = clamp(100 - (w.temp < a.tempMin ? (a.tempMin - w.temp) * 5 : w.temp > a.tempMax ? (w.temp - a.tempMax) * 5 : 0), 0, 100);
    const hs = clamp(100 - (w.humidity < a.humidityMin ? (a.humidityMin - w.humidity) * 2 : w.humidity > a.humidityMax ? (w.humidity - a.humidityMax) * 2 : 0), 0, 100);
    const rs = clamp(100 - (w.rainfall < a.rainfallMin ? (a.rainfallMin - w.rainfall) * 1.5 : w.rainfall > a.rainfallMax ? (w.rainfall - a.rainfallMax) * 1.5 : 0) / 10, 0, 100);
    const as_ = clamp(100 - (w.altitude < a.altitudeMin ? (a.altitudeMin - w.altitude) * 0.1 : w.altitude > a.altitudeMax ? (w.altitude - a.altitudeMax) * 0.1 : 0), 0, 100);
    return Math.round(ts * 0.40 + hs * 0.25 + rs * 0.20 + as_ * 0.15);
}

function buildDemoExplanation(name, cityKey, w, a, score) {
    const cityName = w.name || cityKey.charAt(0).toUpperCase() + cityKey.slice(1);
    const issues = [];
    if (w.temp < a.tempMin) issues.push(`temperature (${w.temp}°C) is too cold`);
    if (w.temp > a.tempMax) issues.push(`temperature (${w.temp}°C) exceeds comfort limit of ${a.tempMax}°C`);
    if (w.humidity < a.humidityMin) issues.push(`humidity (${w.humidity}%) is too dry`);
    if (w.humidity > a.humidityMax) issues.push(`humidity (${w.humidity}%) is too high`);
    if (w.altitude < a.altitudeMin) issues.push(`altitude is below ${a.altitudeMin}m requirement`);

    if (issues.length === 0) {
        return `✅ ${name} can thrive in ${cityName}! All climate parameters are within comfortable ranges.`;
    }
    return `⚠️ ${name} in ${cityName} faces challenges: ${issues.join(', ')}. Score: ${score}%.`;
}

function getScoreMeta(score) {
    if (score >= 90) return { category: 'Excellent Match', color: '#10b981' };
    if (score >= 70) return { category: 'Good Match', color: '#f59e0b' };
    if (score >= 50) return { category: 'Moderate Match', color: '#f97316' };
    return { category: 'Not Recommended', color: '#ef4444' };
}

// =============================================
// ADMIN DASHBOARD
// =============================================
async function loadAdminDashboard() {
    try {
        const res = await fetch(`${API_BASE}/api/admin/analytics`, {
            headers: { Authorization: `Bearer ${App.token}` }
        });

        if (!res.ok) { showToast('Failed to load admin analytics.', 'error'); return; }
        const data = await res.json();

        setText('admin-stat-users', data.totalUsers ?? 0);
        setText('admin-stat-animals', data.totalAnimals ?? 0);
        setText('admin-stat-searches', data.totalSearches ?? 0);
        setText('admin-stat-recs', data.totalRecommendations ?? 0);

        // Render search queries
        const searchList = document.getElementById('admin-recent-searches');
        if (searchList && data.recentSearches?.length > 0) {
            searchList.innerHTML = data.recentSearches.map(s =>
                `<li class="py-2.5 flex items-center space-x-2 text-xs">
                    <i class="fa-solid fa-magnifying-glass text-brand-400 flex-shrink-0"></i>
                    <span class="truncate">${s.queryText}</span>
                    <span class="text-slate-400 flex-shrink-0">${formatRelTime(s.timestamp)}</span>
                </li>`
            ).join('');
        } else if (searchList) {
            searchList.innerHTML = '<li class="py-6 text-center text-slate-400 text-xs">No search queries recorded yet.</li>';
        }

        // Render feedback table
        const feedTable = document.getElementById('admin-feedback-table');
        if (feedTable && data.feedbacks?.length > 0) {
            feedTable.innerHTML = data.feedbacks.map(f =>
                `<tr>
                    <td class="p-4 font-semibold text-sm">${f.name}</td>
                    <td class="p-4 text-sm text-slate-500">${f.email}</td>
                    <td class="p-4 text-sm text-slate-600 dark:text-slate-400 max-w-xs truncate">${f.message}</td>
                </tr>`
            ).join('');
        } else if (feedTable) {
            feedTable.innerHTML = '<tr><td colspan="3" class="p-6 text-center text-slate-400 text-xs">No feedback messages yet.</td></tr>';
        }

        // Build Chart
        const catDist = data.matchCategoryDistribution || {};
        buildAdminChart(catDist);

        // Load animal table
        await loadAdminAnimalTable();

    } catch (e) {
        showToast('Admin analytics error: ' + e.message, 'error');
    }
}

function buildAdminChart(catDist) {
    const ctx = document.getElementById('admin-analytics-chart');
    if (!ctx) return;

    if (App.adminChart) { App.adminChart.destroy(); App.adminChart = null; }

    const labels = Object.keys(catDist).length > 0 ? Object.keys(catDist) : ['Excellent Match', 'Good Match', 'Moderate Match', 'Not Recommended'];
    const values = Object.keys(catDist).length > 0 ? Object.values(catDist) : [0, 0, 0, 0];

    App.adminChart = new Chart(ctx, {
        type: 'doughnut',
        data: {
            labels,
            datasets: [{
                data: values.length > 0 ? values : [1, 1, 1, 1],
                backgroundColor: ['#10b981', '#f59e0b', '#f97316', '#ef4444'],
                borderWidth: 0,
                hoverOffset: 8,
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
                legend: { position: 'bottom', labels: { padding: 16, font: { size: 12 } } }
            },
            cutout: '65%'
        }
    });
}

async function loadAdminAnimalTable() {
    const tbody = document.getElementById('admin-animals-table');
    if (!tbody) return;

    try {
        const res = await fetch(`${API_BASE}/api/animals`);
        const animals = res.ok ? await res.json() : [];

        if (animals.length === 0) {
            tbody.innerHTML = '<tr><td colspan="5" class="p-6 text-center text-slate-400 text-xs">No animals in database.</td></tr>';
            return;
        }

        tbody.innerHTML = animals.map(a => `
            <tr>
                <td class="p-4 font-semibold text-sm">${a.name}</td>
                <td class="p-4 text-sm"><span class="px-2 py-0.5 rounded-full text-xs font-bold bg-brand-500/10 text-brand-600">${a.category}</span></td>
                <td class="p-4 text-xs text-slate-500">${a.tempMin}°C – ${a.tempMax}°C</td>
                <td class="p-4 text-xs text-slate-500">${a.humidityMin}% – ${a.humidityMax}%</td>
                <td class="p-4">
                    <div class="flex space-x-2">
                        <button onclick="openEditAnimalModal(${JSON.stringify(a).replace(/"/g, '&quot;')})"
                                class="px-3 py-1 text-xs font-bold rounded-lg bg-amber-500/10 text-amber-600 hover:bg-amber-500 hover:text-white transition-colors">
                            <i class="fa-solid fa-pen-to-square"></i>
                        </button>
                        <button onclick="deleteAnimal(${a.id})"
                                class="px-3 py-1 text-xs font-bold rounded-lg bg-rose-500/10 text-rose-600 hover:bg-rose-500 hover:text-white transition-colors">
                            <i class="fa-solid fa-trash"></i>
                        </button>
                    </div>
                </td>
            </tr>`).join('');
    } catch (e) {
        tbody.innerHTML = '<tr><td colspan="5" class="p-6 text-center text-rose-400 text-xs">Error loading animals.</td></tr>';
    }
}

// =============================================
// ADMIN ANIMAL CRUD
// =============================================
function openAddAnimalModal() {
    document.getElementById('animal-modal-title').textContent = 'Add New Animal Profile';
    document.getElementById('edit-animal-id').value = '';
    document.getElementById('animal-form').reset();
    document.getElementById('animal-modal').classList.remove('hidden');
    document.getElementById('animal-modal').classList.add('flex');
}

function openEditAnimalModal(animal) {
    document.getElementById('animal-modal-title').textContent = 'Edit Animal Profile';
    document.getElementById('edit-animal-id').value = animal.id;
    document.getElementById('form-name').value = animal.name || '';
    document.getElementById('form-scientific').value = animal.scientificName || '';
    document.getElementById('form-category').value = animal.category || 'Pet';
    document.getElementById('form-breed').value = animal.breed || '';
    document.getElementById('form-image').value = animal.imageUrl || '';
    document.getElementById('form-habitat').value = animal.habitat || '';
    document.getElementById('form-native').value = animal.nativeRegion || '';
    document.getElementById('form-lifespan').value = animal.lifespan || '';
    document.getElementById('form-temp-min').value = animal.tempMin ?? '';
    document.getElementById('form-temp-max').value = animal.tempMax ?? '';
    document.getElementById('form-humid-min').value = animal.humidityMin ?? '';
    document.getElementById('form-humid-max').value = animal.humidityMax ?? '';
    document.getElementById('form-rain-min').value = animal.rainfallMin ?? '';
    document.getElementById('form-rain-max').value = animal.rainfallMax ?? '';
    document.getElementById('form-alt-min').value = animal.altitudeMin ?? '';
    document.getElementById('form-alt-max').value = animal.altitudeMax ?? '';
    document.getElementById('form-exercise').value = animal.exerciseLevel || 'Medium';
    document.getElementById('form-grooming').value = animal.groomingLevel || 'Medium';
    document.getElementById('form-food').value = animal.food || '';
    document.getElementById('form-water').value = animal.waterRequirement || '';
    document.getElementById('form-cost').value = animal.maintenanceCost ?? '';
    document.getElementById('form-shelter').value = animal.shelterRequirement || '';

    document.getElementById('animal-modal').classList.remove('hidden');
    document.getElementById('animal-modal').classList.add('flex');
}

function closeAnimalModal() {
    document.getElementById('animal-modal').classList.add('hidden');
    document.getElementById('animal-modal').classList.remove('flex');
}

async function submitAnimalForm(event) {
    event.preventDefault();
    const id = document.getElementById('edit-animal-id').value;
    const payload = {
        name: document.getElementById('form-name').value,
        scientificName: document.getElementById('form-scientific').value,
        category: document.getElementById('form-category').value,
        breed: document.getElementById('form-breed').value,
        imageUrl: document.getElementById('form-image').value,
        habitat: document.getElementById('form-habitat').value,
        nativeRegion: document.getElementById('form-native').value,
        lifespan: document.getElementById('form-lifespan').value,
        tempMin: parseFloat(document.getElementById('form-temp-min').value),
        tempMax: parseFloat(document.getElementById('form-temp-max').value),
        humidityMin: parseFloat(document.getElementById('form-humid-min').value),
        humidityMax: parseFloat(document.getElementById('form-humid-max').value),
        rainfallMin: parseFloat(document.getElementById('form-rain-min').value) || 0,
        rainfallMax: parseFloat(document.getElementById('form-rain-max').value) || 9999,
        altitudeMin: parseFloat(document.getElementById('form-alt-min').value) || 0,
        altitudeMax: parseFloat(document.getElementById('form-alt-max').value) || 9999,
        exerciseLevel: document.getElementById('form-exercise').value,
        groomingLevel: document.getElementById('form-grooming').value,
        food: document.getElementById('form-food').value,
        waterRequirement: document.getElementById('form-water').value,
        maintenanceCost: parseFloat(document.getElementById('form-cost').value) || 0,
        shelterRequirement: document.getElementById('form-shelter').value,
    };

    const method = id ? 'PUT' : 'POST';
    const url = id ? `/api/admin/animals/${id}` : '/api/admin/animals';

    try {
        const res = await fetch(url, {
            method,
            headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${App.token}` },
            body: JSON.stringify(payload)
        });

        if (res.ok) {
            showToast(id ? 'Animal updated successfully!' : 'Animal added successfully!', 'success');
            closeAnimalModal();
            await loadAllAnimals();
            await loadAdminAnimalTable();
        } else {
            showToast('Error saving animal data.', 'error');
        }
    } catch (e) {
        showToast('Network error: ' + e.message, 'error');
    }
}

async function deleteAnimal(id) {
    if (!confirm('Are you sure you want to delete this animal profile? This action cannot be undone.')) return;

    try {
        const res = await fetch(`${API_BASE}/api/admin/animals/${id}`, {
            method: 'DELETE',
            headers: { Authorization: `Bearer ${App.token}` }
        });

        if (res.ok) {
            showToast('Animal deleted successfully.', 'success');
            await loadAllAnimals();
            await loadAdminAnimalTable();
        } else {
            showToast('Error deleting animal.', 'error');
        }
    } catch (e) {
        showToast('Network error: ' + e.message, 'error');
    }
}

// =============================================
// AI CHAT ASSISTANT
// =============================================
function toggleChatDrawer() {
    const drawer = document.getElementById('chat-drawer');
    const isOpen = !drawer.classList.contains('translate-x-full');
    drawer.classList.toggle('translate-x-full', isOpen);
    // Remove unread badge
    const badge = document.querySelector('#chat-drawer ~ button span');
    if (badge) badge.style.display = 'none';
}

function sendQuickChat(msg) {
    document.getElementById('chat-input').value = msg;
    submitChatMessage(new Event('submit'));
}

async function submitChatMessage(event) {
    event.preventDefault();
    const input = document.getElementById('chat-input');
    const message = input.value.trim();
    if (!message) return;

    input.value = '';
    appendChatBubble('user', message);

    // Show typing indicator
    const typingId = appendTypingIndicator();

    try {
        const res = await fetch(`${API_BASE}/api/chat`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json', ...(App.token ? { Authorization: `Bearer ${App.token}` } : {}) },
            body: JSON.stringify({ message })
        });

        removeTypingIndicator(typingId);

        if (res.ok) {
            const data = await res.json();
            appendChatBubble('ai', data.response);
        } else {
            appendChatBubble('ai', '⚠️ Sorry, I could not process your request. Please try again.');
        }
    } catch (e) {
        removeTypingIndicator(typingId);
        appendChatBubble('ai', '⚠️ Network error. Please check your connection.');
    }
}

function appendChatBubble(role, text) {
    const history = document.getElementById('chat-message-history');
    const div = document.createElement('div');
    div.className = `flex ${role === 'user' ? 'justify-end' : 'items-start space-x-3'}`;

    if (role === 'ai') {
        div.innerHTML = `
            <div class="w-8 h-8 rounded-full bg-brand-500/15 flex items-center justify-center text-brand-600 text-sm flex-shrink-0">
                <i class="fa-solid fa-robot"></i>
            </div>
            <div class="chat-bubble-ai">${text}</div>`;
    } else {
        div.innerHTML = `<div class="chat-bubble-user">${text}</div>`;
    }

    history.appendChild(div);
    history.scrollTop = history.scrollHeight;
}

function appendTypingIndicator() {
    const id = 'typing-' + Date.now();
    const div = document.createElement('div');
    div.id = id;
    div.className = 'flex items-start space-x-3';
    div.innerHTML = `
        <div class="w-8 h-8 rounded-full bg-brand-500/15 flex items-center justify-center text-brand-600 text-sm flex-shrink-0">
            <i class="fa-solid fa-robot"></i>
        </div>
        <div class="chat-bubble-ai flex items-center">
            <div class="loading-dots"><span></span><span></span><span></span></div>
        </div>`;
    document.getElementById('chat-message-history').appendChild(div);
    document.getElementById('chat-message-history').scrollTop = document.getElementById('chat-message-history').scrollHeight;
    return id;
}

function removeTypingIndicator(id) {
    const el = document.getElementById(id);
    if (el) el.remove();
}

// =============================================
// FEEDBACK FORM (Landing Page)
// =============================================
async function submitFeedback(event) {
    event.preventDefault();
    const status = document.getElementById('feedback-status');
    const name = document.getElementById('feedback-name').value.trim();
    const email = document.getElementById('feedback-email').value.trim();
    const message = document.getElementById('feedback-message').value.trim();

    status.textContent = 'Sending...';
    status.className = 'text-xs text-center font-bold text-slate-400';

    try {
        const res = await fetch(`${API_BASE}/api/feedback`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ name, email, message })
        });

        const data = await res.json();
        if (res.ok) {
            status.textContent = '✅ ' + data.message;
            status.className = 'text-xs text-center font-bold text-brand-500';
            document.getElementById('feedback-form').reset();
        } else {
            status.textContent = '❌ ' + (data.message || 'Failed to send message.');
            status.className = 'text-xs text-center font-bold text-rose-500';
        }
    } catch (e) {
        status.textContent = '❌ Network error. Please try again.';
        status.className = 'text-xs text-center font-bold text-rose-500';
    }
}

// =============================================
// FAQ ACCORDION
// =============================================
function toggleFaq(btn) {
    const answer = btn.nextElementSibling;
    const icon = btn.querySelector('i');
    const isOpen = !answer.classList.contains('hidden');
    answer.classList.toggle('hidden', isOpen);
    icon.style.transform = isOpen ? '' : 'rotate(180deg)';
}

// =============================================
// UTILITY FUNCTIONS
// =============================================
function setText(id, value) {
    const el = document.getElementById(id);
    if (el) el.textContent = value;
}

function clamp(val, min, max) {
    return Math.min(max, Math.max(min, val));
}

function getScoreClass(score) {
    if (score >= 90) return 'score-excellent';
    if (score >= 70) return 'score-good';
    if (score >= 50) return 'score-moderate';
    return 'score-poor';
}

function getScoreColor(score) {
    if (score >= 90) return '#10b981';
    if (score >= 70) return '#f59e0b';
    if (score >= 50) return '#f97316';
    return '#ef4444';
}

function getScoreEmoji(score) {
    if (score >= 90) return '🟢';
    if (score >= 70) return '🟡';
    if (score >= 50) return '🟠';
    return '🔴';
}

function formatRelTime(ts) {
    if (!ts) return '';
    const date = new Date(ts);
    const diff = Math.floor((Date.now() - date.getTime()) / 1000);
    if (diff < 60) return 'just now';
    if (diff < 3600) return `${Math.floor(diff / 60)}m ago`;
    if (diff < 86400) return `${Math.floor(diff / 3600)}h ago`;
    return `${Math.floor(diff / 86400)}d ago`;
}

// =============================================
// TOAST NOTIFICATIONS
// =============================================
let toastTimer = null;

function showToast(message, type = 'info') {
    let toast = document.getElementById('toast');
    if (!toast) {
        toast = document.createElement('div');
        toast.id = 'toast';
        document.body.appendChild(toast);
    }

    toast.className = `show ${type}`;
    toast.textContent = message;

    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => {
        toast.classList.remove('show');
    }, 3000);
}
