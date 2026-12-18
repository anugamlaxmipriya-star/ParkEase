import React, { useEffect, useMemo, useRef, useState } from 'react';
import logoUrl from '../images/parkease-logo.png';

const SEED_LOCATIONS = [
  {
    id: 1,
    locationName: 'Cyber Towers Smart Parking',
    country: 'India',
    state: 'Telangana',
    district: 'Hyderabad',
    city: 'Hyderabad',
    area: 'Hitech City',
    address: 'Plot 14, HITEC City Main Road, Hitech City, Hyderabad, Telangana 500081',
    totalSlots: 10,
    availableSlots: 7,
    occupiedSlots: 2,
    pricePerHour: 50,
    description: '[DEMO] 24/7 covered parking near Cyber Towers Junction.',
  },
  {
    id: 2,
    locationName: 'Madhapur Metro Plaza Parking',
    country: 'India',
    state: 'Telangana',
    district: 'Hyderabad',
    city: 'Hyderabad',
    area: 'Madhapur',
    address: '100 Feet Road, Madhapur, Hyderabad, Telangana 500081',
    totalSlots: 8,
    availableSlots: 6,
    occupiedSlots: 1,
    pricePerHour: 40,
    description: '[DEMO] Shaded parking opposite Madhapur Metro Station.',
  },
  {
    id: 3,
    locationName: 'Gachibowli Financial Hub Deck',
    country: 'India',
    state: 'Telangana',
    district: 'Hyderabad',
    city: 'Hyderabad',
    area: 'Gachibowli',
    address: 'ISB Road, Financial District, Gachibowli, Hyderabad, Telangana 500032',
    totalSlots: 8,
    availableSlots: 6,
    occupiedSlots: 2,
    pricePerHour: 50,
    description: '[DEMO] Secure parking serving Gachibowli and the Financial District.',
  },
  {
    id: 4,
    locationName: 'Ameerpet Metro Multi-Level Parking',
    country: 'India',
    state: 'Telangana',
    district: 'Hyderabad',
    city: 'Hyderabad',
    area: 'Ameerpet',
    address: 'Satyam Theatre Road, Ameerpet, Hyderabad, Telangana 500038',
    totalSlots: 8,
    availableSlots: 7,
    occupiedSlots: 1,
    pricePerHour: 30,
    description: '[DEMO] Central parking adjacent to Ameerpet Interchange Metro.',
  },
  {
    id: 5,
    locationName: 'Kukatpally KPHB Forum Parking',
    country: 'India',
    state: 'Telangana',
    district: 'Hyderabad',
    city: 'Hyderabad',
    area: 'Kukatpally',
    address: 'KPHB Colony Main Road, Kukatpally, Hyderabad, Telangana 500072',
    totalSlots: 8,
    availableSlots: 6,
    occupiedSlots: 1,
    pricePerHour: 40,
    description: '[DEMO] Family parking near KPHB Metro and Nexus Mall.',
  },
  {
    id: 6,
    locationName: 'Hanamkonda Chowrasta Smart Deck',
    country: 'India',
    state: 'Telangana',
    district: 'Warangal',
    city: 'Warangal',
    area: 'Hanamkonda',
    address: 'Nakkalagutta Main Road, Hanamkonda, Warangal, Telangana 506001',
    totalSlots: 8,
    availableSlots: 6,
    occupiedSlots: 1,
    pricePerHour: 25,
    description: '[DEMO] Covered parking near Hanamkonda commercial center.',
  },
  {
    id: 7,
    locationName: 'Kazipet Railway Junction Parking',
    country: 'India',
    state: 'Telangana',
    district: 'Warangal',
    city: 'Warangal',
    area: 'Kazipet',
    address: 'Station Road, Kazipet, Warangal, Telangana 506003',
    totalSlots: 6,
    availableSlots: 4,
    occupiedSlots: 1,
    pricePerHour: 20,
    description: '[DEMO] Commuter parking opposite Kazipet Junction Main Gate.',
  },
  {
    id: 8,
    locationName: 'Karimnagar Tower Circle Plaza',
    country: 'India',
    state: 'Telangana',
    district: 'Karimnagar',
    city: 'Karimnagar',
    area: 'Karimnagar town',
    address: 'Prakasham Gunj Road, Karimnagar town, Telangana 505001',
    totalSlots: 6,
    availableSlots: 4,
    occupiedSlots: 1,
    pricePerHour: 20,
    description: '[DEMO] Central parking near Tower Circle and the Collectorate.',
  },
  {
    id: 9,
    locationName: 'Khammam Bus Stand Smart Lot',
    country: 'India',
    state: 'Telangana',
    district: 'Khammam',
    city: 'Khammam',
    area: 'Khammam town',
    address: 'Wyra Road, Khammam town, Telangana 507001',
    totalSlots: 6,
    availableSlots: 4,
    occupiedSlots: 1,
    pricePerHour: 20,
    description: '[DEMO] Town-center parking opposite TSRTC Bus Stand.',
  },
  {
    id: 10,
    locationName: 'Nizamabad Station Road Hub',
    country: 'India',
    state: 'Telangana',
    district: 'Nizamabad',
    city: 'Nizamabad',
    area: 'Nizamabad town',
    address: 'Station Road, Subhash Nagar, Nizamabad, Telangana 503001',
    totalSlots: 6,
    availableSlots: 4,
    occupiedSlots: 1,
    pricePerHour: 20,
    description: '[DEMO] Parking near Nizamabad Railway Station and Clock Tower.',
  },
];

const SLOT_TYPES = ['ALL', 'STANDARD', 'COMPACT', 'SUV', 'EV_CHARGING', 'HANDICAP'];
const DEMO_DISTRICTS = ['Hyderabad', 'Warangal', 'Karimnagar', 'Khammam', 'Nizamabad'];
const SEED_SLOTS_BY_LOCATION = Object.fromEntries(
  SEED_LOCATIONS.map((location) => [
    location.id,
    Array.from({ length: location.totalSlots }, (_, index) => {
      const status =
        index < location.availableSlots
          ? 'AVAILABLE'
          : index < location.availableSlots + location.occupiedSlots
            ? 'OCCUPIED'
            : 'RESERVED';
      return {
        id: location.id * 100 + index + 1,
        slotNumber: `${String.fromCharCode(65 + Math.floor(index / 6))}${(index % 6) + 1}`,
        slotType: ['STANDARD', 'COMPACT', 'SUV', 'EV_CHARGING', 'HANDICAP'][index % 5],
        status,
      };
    }),
  ])
);
const PAYMENT_METHODS = [
  { value: 'CARD', label: 'Credit / Debit Card' },
  { value: 'UPI', label: 'UPI Instant Pay' },
  { value: 'NET_BANKING', label: 'Net Banking' },
  { value: 'WALLET', label: 'Wallet' },
];

function todayIso() {
  return new Date().toISOString().split('T')[0];
}

function computeDurationMinutes(entryTime, exitTime) {
  if (!entryTime || !exitTime) return 0;
  const [eh, em] = entryTime.split(':').map(Number);
  const [xh, xm] = exitTime.split(':').map(Number);
  return xh * 60 + xm - (eh * 60 + em);
}

function formatSlotType(type) {
  return type.replace('_', ' ');
}

function formatRupees(amount) {
  return new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    minimumFractionDigits: 2,
  }).format(Number(amount) || 0);
}

async function apiRequest(path, { method = 'GET', body, token } = {}) {
  const headers = { 'Content-Type': 'application/json' };
  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }
  const res = await fetch(path, {
    method,
    headers,
    body: body ? JSON.stringify(body) : undefined,
  });
  const text = await res.text();
  const data = text ? JSON.parse(text) : null;
  if (!res.ok) {
    throw new Error(data?.message || `Request failed (${res.status})`);
  }
  return data;
}

function LocationFilters({
  stateOptions,
  districtOptions,
  selectedState,
  selectedDistrict,
  searchQuery,
  onStateChange,
  onDistrictChange,
  onSearchChange,
}) {
  return (
    <div className="district-search-bar">
      <div className="field">
        <label htmlFor="country-filter">Country</label>
        <input id="country-filter" type="text" value="India" readOnly />
      </div>
      <div className="field">
        <label htmlFor="state-filter">State</label>
        <select id="state-filter" value={selectedState} onChange={onStateChange}>
          {stateOptions.map((state) => (
            <option key={state} value={state}>
              {state}
            </option>
          ))}
        </select>
      </div>
      <div className="field">
        <label htmlFor="district-filter">District</label>
        <select
          id="district-filter"
          value={selectedDistrict}
          onChange={onDistrictChange}
          disabled={districtOptions.length === 0}
        >
          <option value="ALL">All districts</option>
          {districtOptions.map((district) => (
            <option key={district} value={district}>
              {district}
            </option>
          ))}
        </select>
      </div>
      <div className="field">
        <label htmlFor="location-search">Area or parking name</label>
        <input
          id="location-search"
          type="search"
          placeholder="e.g., Hitech City, Madhapur"
          value={searchQuery}
          onChange={onSearchChange}
        />
      </div>
    </div>
  );
}

export default function App() {
  const [page, setPage] = useState('home');
  const [menuOpen, setMenuOpen] = useState(false);
  const [backendOnline, setBackendOnline] = useState(false);
  const [locationError, setLocationError] = useState('');
  const [availabilityError, setAvailabilityError] = useState('');

  const [token, setToken] = useState(() => localStorage.getItem('parkease_token') || '');
  const [user, setUser] = useState(() => {
    try {
      const raw = localStorage.getItem('parkease_user');
      return raw ? JSON.parse(raw) : null;
    } catch {
      return null;
    }
  });

  const [locations, setLocations] = useState(SEED_LOCATIONS);
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedState, setSelectedState] = useState('Telangana');
  const [selectedDistrict, setSelectedDistrict] = useState('Hyderabad');
  const [stateOptions, setStateOptions] = useState(['Telangana']);
  const [districtOptions, setDistrictOptions] = useState(DEMO_DISTRICTS);
  const [selectedLocationId, setSelectedLocationId] = useState(1);

  const [slotsByLocation, setSlotsByLocation] = useState(SEED_SLOTS_BY_LOCATION);
  const [slotTypeFilter, setSlotTypeFilter] = useState('ALL');
  const [slotStatusFilter, setSlotStatusFilter] = useState('ALL');

  const [bookingDate, setBookingDate] = useState(todayIso);
  const [entryTime, setEntryTime] = useState('09:00');
  const [exitTime, setExitTime] = useState('12:00');
  const [paymentMethod, setPaymentMethod] = useState('CARD');
  const [vehiclePlate, setVehiclePlate] = useState('');
  const [selectedSlot, setSelectedSlot] = useState(null);

  const [bookings, setBookings] = useState([]);
  const [bookingFeedback, setBookingFeedback] = useState(null);
  const [bookingBusy, setBookingBusy] = useState(false);
  const [demoPaymentOrder, setDemoPaymentOrder] = useState(null);
  const checkoutIdempotencyKey = useRef(null);

  // Auth form state
  const [authMode, setAuthMode] = useState('login');
  const [authForm, setAuthForm] = useState({ name: '', email: '', phone: '', password: '' });
  const [authError, setAuthError] = useState('');
  const [authBusy, setAuthBusy] = useState(false);

  useEffect(() => {
    let active = true;
    async function bootstrap() {
      try {
        await apiRequest('/api/health');
        if (!active) return;
        setBackendOnline(true);
      } catch {
        if (active) setBackendOnline(false);
      }
    }
    bootstrap();
    return () => {
      active = false;
    };
  }, []);

  useEffect(() => {
    if (!backendOnline) return;
    let active = true;
    async function loadStates() {
      try {
        const remoteStates = await apiRequest('/api/locations/states');
        if (active && Array.isArray(remoteStates)) {
          setStateOptions([...new Set(['Telangana', ...remoteStates])]);
        }
      } catch (err) {
        if (active) setLocationError(err.message || 'Could not load states from the parking service.');
      }
    }
    loadStates();
    return () => {
      active = false;
    };
  }, [backendOnline]);

  useEffect(() => {
    if (!backendOnline) return;
    let active = true;
    async function loadDistricts() {
      try {
        const params = new URLSearchParams({ state: selectedState });
        const remoteDistricts = await apiRequest(`/api/locations/districts?${params.toString()}`);
        if (active && Array.isArray(remoteDistricts)) {
          const districts =
            selectedState === 'Telangana'
              ? [...new Set(['Hyderabad', ...remoteDistricts])]
              : remoteDistricts;
          setDistrictOptions(districts);
        }
      } catch (err) {
        if (active) setLocationError(err.message || 'Could not load districts from the parking service.');
      }
    }
    loadDistricts();
    return () => {
      active = false;
    };
  }, [backendOnline, selectedState]);

  useEffect(() => {
    if (!backendOnline) return;
    let active = true;
    async function searchLocations() {
      try {
        const params = new URLSearchParams({ state: selectedState });
        if (selectedDistrict !== 'ALL') params.set('district', selectedDistrict);
        if (searchQuery.trim()) params.set('search', searchQuery.trim());
        const remoteLocations = await apiRequest(`/api/locations?${params.toString()}`);
        if (active && Array.isArray(remoteLocations)) {
          setLocations(remoteLocations);
          setLocationError('');
        }
      } catch (err) {
        if (active) setLocationError(err.message || 'Could not search parking locations.');
      }
    }
    searchLocations();
    return () => {
      active = false;
    };
  }, [backendOnline, selectedState, selectedDistrict, searchQuery]);

  useEffect(() => {
    if (!backendOnline || !selectedLocationId) {
      setAvailabilityError('');
      return;
    }
    let active = true;
    async function loadSlots() {
      try {
        const params = new URLSearchParams();
        if (bookingDate && entryTime && exitTime && computeDurationMinutes(entryTime, exitTime) > 0) {
          params.set('date', bookingDate);
          params.set('entryTime', entryTime);
          params.set('exitTime', exitTime);
        }
        const query = params.toString() ? `?${params.toString()}` : '';
        const remoteSlots = await apiRequest(`/api/locations/${selectedLocationId}/slots${query}`);
        if (active && Array.isArray(remoteSlots)) {
          setSlotsByLocation((prev) => ({ ...prev, [selectedLocationId]: remoteSlots }));
          setAvailabilityError('');
        }
      } catch (err) {
        if (active) {
          setAvailabilityError(err.message || 'Could not load live slot availability.');
        }
      }
    }
    loadSlots();
    return () => {
      active = false;
    };
  }, [backendOnline, selectedLocationId, bookingDate, entryTime, exitTime]);

  useEffect(() => {
    if (!backendOnline || !token) return;
    let active = true;
    async function loadMyBookings() {
      try {
        const list = await apiRequest('/api/bookings', { token });
        if (active && Array.isArray(list)) {
          setBookings(list);
        }
      } catch {
        // Ignore if bookings endpoint is unavailable
      }
    }
    loadMyBookings();
    return () => {
      active = false;
    };
  }, [backendOnline, token]);

  const filteredLocations = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return locations.filter(
      (loc) => {
        const matchesState = (loc.state || 'Telangana').toLowerCase() === selectedState.toLowerCase();
        const matchesDistrict =
          selectedDistrict === 'ALL' ||
          (loc.district || '').toLowerCase() === selectedDistrict.toLowerCase();
        const matchesSearch =
          !q ||
          [loc.locationName, loc.address, loc.area, loc.city, loc.district]
            .filter(Boolean)
            .some((value) => value.toLowerCase().includes(q));
        return matchesState && matchesDistrict && matchesSearch;
      }
    );
  }, [locations, searchQuery, selectedState, selectedDistrict]);

  useEffect(() => {
    if (filteredLocations.length === 0) {
      if (selectedSlot) setSelectedSlot(null);
      return;
    }
    if (
      !filteredLocations.some((location) => location.id === Number(selectedLocationId))
    ) {
      setSelectedLocationId(filteredLocations[0].id);
      setSelectedSlot(null);
    }
  }, [filteredLocations, selectedLocationId, selectedSlot]);

  const currentLocation = useMemo(
    () => filteredLocations.find((loc) => loc.id === Number(selectedLocationId)) || filteredLocations[0],
    [filteredLocations, selectedLocationId]
  );

  const currentSlots = useMemo(() => {
    if (!currentLocation) return [];
    const raw = slotsByLocation[Number(selectedLocationId)] || [];
    return raw.filter((slot) => {
      const matchesType = slotTypeFilter === 'ALL' || slot.slotType === slotTypeFilter;
      const effectiveStatus =
        slot.availableForWindow === false && slot.status === 'AVAILABLE' ? 'RESERVED' : slot.status;
      const matchesStatus = slotStatusFilter === 'ALL' || effectiveStatus === slotStatusFilter;
      return matchesType && matchesStatus;
    });
  }, [currentLocation, slotsByLocation, selectedLocationId, slotTypeFilter, slotStatusFilter]);

  const durationMinutes = computeDurationMinutes(entryTime, exitTime);
  const estimatedTotal = useMemo(() => {
    if (!currentLocation || durationMinutes <= 0) return 0;
    return Number(((currentLocation.pricePerHour * durationMinutes) / 60).toFixed(2));
  }, [currentLocation, durationMinutes]);

  function navigate(target) {
    setPage(target);
    setMenuOpen(false);
    setBookingFeedback(null);
  }

  function openLocationSlots(locationId) {
    setSelectedLocationId(locationId);
    setSelectedSlot(null);
    navigate('slots');
  }

  function persistSession(nextToken, nextUser) {
    setToken(nextToken);
    setUser(nextUser);
    localStorage.setItem('parkease_token', nextToken);
    localStorage.setItem('parkease_user', JSON.stringify(nextUser));
  }

  function handleLogout() {
    setToken('');
    setUser(null);
    localStorage.removeItem('parkease_token');
    localStorage.removeItem('parkease_user');
    navigate('home');
  }

  async function handleAuthSubmit(e) {
    e.preventDefault();
    setAuthError('');
    setAuthBusy(true);

    try {
      if (backendOnline) {
        const endpoint = authMode === 'login' ? '/api/auth/login' : '/api/auth/register';
        const payload =
          authMode === 'login'
            ? { email: authForm.email, password: authForm.password }
            : authForm;
        const data = await apiRequest(endpoint, { method: 'POST', body: payload });
        persistSession(data.token, data.user);
      } else {
        const demoUser = {
          id: 99,
          name: authMode === 'register' ? authForm.name : authForm.email.split('@')[0] || 'Alex Morgan',
          email: authForm.email,
          phone: authForm.phone || '+91-98765-43210',
          role: 'USER',
        };
        persistSession('demo-local-session', demoUser);
      }
      navigate('slots');
    } catch (err) {
      setAuthError(err.message || 'Authentication failed');
    } finally {
      setAuthBusy(false);
    }
  }

  async function handleConfirmBooking(e) {
    e.preventDefault();
    setBookingFeedback(null);

    if (!user) {
      setBookingFeedback({
        type: 'error',
        text: 'Please sign in before starting a payment.',
      });
      return;
    }
    if (!selectedSlot) {
      setBookingFeedback({ type: 'error', text: 'Select an available parking slot first.' });
      return;
    }
    if (!currentLocation) {
      setBookingFeedback({ type: 'error', text: 'Choose a parking location before booking.' });
      return;
    }
    if (durationMinutes < 30) {
      setBookingFeedback({
        type: 'error',
        text: 'Exit time must be at least 30 minutes after entry time.',
      });
      return;
    }
    if (!backendOnline || !token || token === 'demo-local-session') {
      setBookingFeedback({
        type: 'error',
        text: 'The demo payment simulator requires the Spring Boot API and MySQL. Sign in with a server account and retry.',
      });
      return;
    }

    setBookingBusy(true);
    setBookingFeedback(null);
    try {
      if (!checkoutIdempotencyKey.current) {
        checkoutIdempotencyKey.current = crypto.randomUUID();
      }
      const order = await apiRequest('/api/payments/demo/orders', {
        method: 'POST',
        token,
        body: {
          locationId: currentLocation.id,
          slotId: selectedSlot.id,
          bookingDate,
          entryTime,
          exitTime,
          paymentMethod,
          expectedAmount: Number(estimatedTotal.toFixed(2)),
          idempotencyKey: checkoutIdempotencyKey.current,
        },
      });
      setDemoPaymentOrder(order);
    } catch (err) {
      if ((err.message || '').includes('no longer active')) {
        checkoutIdempotencyKey.current = null;
      }
      setBookingFeedback({ type: 'error', text: err.message || 'Could not prepare demo payment.' });
    } finally {
      setBookingBusy(false);
    }
  }

  async function handleDemoPayment(outcome) {
    if (!demoPaymentOrder) return;
    setBookingBusy(true);
    setBookingFeedback(null);
    try {
      const result = await apiRequest(
        `/api/payments/demo/orders/${encodeURIComponent(demoPaymentOrder.orderId)}/simulate`,
        { method: 'POST', token, body: { outcome } }
      );
      if (result.status === 'SUCCESS' && result.booking) {
        const created = result.booking;
        setBookings((prev) => [created, ...prev.filter((booking) => booking.id !== created.id)]);
        setDemoPaymentOrder(null);
        checkoutIdempotencyKey.current = null;
        setSelectedSlot(null);
        setVehiclePlate('');
        navigate('bookings');
      } else {
        setDemoPaymentOrder(null);
        checkoutIdempotencyKey.current = null;
        setBookingFeedback({
          type: 'error',
          text: `${result.message || 'Demo payment failed.'} No booking was confirmed.`,
        });
      }
    } catch (err) {
      setBookingFeedback({
        type: 'error',
        text: `Could not complete the demo payment: ${err.message}. You can retry this result.`,
      });
    } finally {
      setBookingBusy(false);
    }
  }

  async function handleCancelBooking(booking) {
    try {
      if (backendOnline && token && token !== 'demo-local-session') {
        const updated = await apiRequest(`/api/bookings/${booking.id}/cancel`, {
          method: 'PATCH',
          token,
        });
        setBookings((prev) => prev.map((b) => (b.id === booking.id ? updated : b)));
      } else {
        setBookings((prev) =>
          prev.map((b) => (b.id === booking.id ? { ...b, bookingStatus: 'CANCELLED' } : b))
        );
        setSlotsByLocation((prev) => ({
          ...prev,
          [booking.locationId]: (prev[booking.locationId] || []).map((slot) =>
            slot.id === booking.slotId ? { ...slot, status: 'AVAILABLE' } : slot
          ),
        }));
      }
    } catch (err) {
      setBookingFeedback({ type: 'error', text: err.message });
    }
  }

  return (
    <div className="app-shell">
      <header className="navbar">
        <div className="container navbar-inner">
          <button type="button" className="brand" onClick={() => navigate('home')}>
            <img src={logoUrl} alt="ParkEase logo" />
            <span className="brand-text">
              <span className="brand-name">ParkEase</span>
              <span className="brand-tag">Smart Urban Parking</span>
            </span>
          </button>

          <nav className={`nav-links ${menuOpen ? 'open' : ''}`}>
            <button
              type="button"
              className={`nav-link ${page === 'home' ? 'active' : ''}`}
              onClick={() => navigate('home')}
            >
              Home
            </button>
            <button
              type="button"
              className={`nav-link ${page === 'slots' ? 'active' : ''}`}
              onClick={() => navigate('slots')}
            >
              Parking Slots
            </button>
            <button
              type="button"
              className={`nav-link ${page === 'bookings' ? 'active' : ''}`}
              onClick={() => navigate('bookings')}
            >
              My Bookings ({bookings.length})
            </button>
            {!user && (
              <button
                type="button"
                className={`nav-link ${page === 'login' ? 'active' : ''}`}
                onClick={() => navigate('login')}
              >
                Login
              </button>
            )}
          </nav>

          <div className="nav-actions">
            <span className={`api-pill ${backendOnline ? 'online' : ''}`}>
              <span className="api-dot" />
              {backendOnline ? 'Live API' : 'Demo Mode'}
            </span>

            {user ? (
              <>
                <span className="user-chip" title={user.name}>
                  {user.name}
                </span>
                <button type="button" className="btn btn-secondary btn-sm" onClick={handleLogout}>
                  Sign Out
                </button>
              </>
            ) : (
              <button
                type="button"
                className="btn btn-primary btn-sm"
                onClick={() => navigate('login')}
              >
                Sign In
              </button>
            )}

            <button
              type="button"
              className="menu-toggle"
              onClick={() => setMenuOpen((o) => !o)}
              aria-label="Toggle navigation menu"
            >
              {menuOpen ? 'Close' : 'Menu'}
            </button>
          </div>
        </div>
      </header>

      <main className="main-content">
        {page === 'home' && (
          <>
            <section className="hero">
              <div className="container hero-grid">
                <div>
                  <span className="hero-badge">Real-Time Bay Availability &amp; Instant Checkout</span>
                  <h1>Reserve your parking bay before you leave home.</h1>
                  <p>
                    Find parking across Telangana by state, district, and neighborhood. Check live
                    availability, choose your exact bay, and reserve in a few steps.
                  </p>
                  <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.75rem' }}>
                    <button
                      type="button"
                      className="btn btn-primary"
                      onClick={() => navigate('slots')}
                    >
                      Browse Parking Slots
                    </button>
                    <button
                      type="button"
                      className="btn btn-secondary"
                      onClick={() => navigate(user ? 'bookings' : 'login')}
                    >
                      {user ? 'View My Bookings' : 'Driver Login'}
                    </button>
                  </div>
                  <div className="hero-stats">
                    <div className="hero-stat">
                      <strong>{locations.length}</strong>
                      <span>Smart Garages</span>
                    </div>
                    <div className="hero-stat">
                      <strong>{locations.reduce((sum, l) => sum + (l.totalSlots || 0), 0)}</strong>
                      <span>Managed Bays</span>
                    </div>
                    <div className="hero-stat">
                      <strong>24/7</strong>
                      <span>ANPR Gate Access</span>
                    </div>
                  </div>
                </div>

                <div className="search-card">
                  <h3>Quick Slot Finder</h3>
                  <form
                    className="form-grid"
                    onSubmit={(e) => {
                      e.preventDefault();
                      if (filteredLocations.length > 0) {
                        setSelectedLocationId(filteredLocations[0].id);
                      }
                      navigate('slots');
                    }}
                  >
                    <div className="field">
                      <label htmlFor="quick-search">Area or parking name</label>
                      <input
                        id="quick-search"
                        type="text"
                        placeholder="e.g., Hitech City, Madhapur..."
                        value={searchQuery}
                        onChange={(e) => setSearchQuery(e.target.value)}
                      />
                    </div>
                    <div className="field">
                      <label htmlFor="quick-date">Parking Date</label>
                      <input
                        id="quick-date"
                        type="date"
                        min={todayIso()}
                        value={bookingDate}
                        onChange={(e) => setBookingDate(e.target.value)}
                      />
                    </div>
                    <div className="form-row-2">
                      <div className="field">
                        <label htmlFor="quick-entry">Entry Time</label>
                        <input
                          id="quick-entry"
                          type="time"
                          value={entryTime}
                          onChange={(e) => setEntryTime(e.target.value)}
                        />
                      </div>
                      <div className="field">
                        <label htmlFor="quick-exit">Exit Time</label>
                        <input
                          id="quick-exit"
                          type="time"
                          value={exitTime}
                          onChange={(e) => setExitTime(e.target.value)}
                        />
                      </div>
                    </div>
                    <button type="submit" className="btn btn-primary btn-block">
                      Find Available Bays
                    </button>
                  </form>
                </div>
              </div>
            </section>

            <section className="container">
              <div className="section-header">
                <div>
                  <h2>Featured Parking Facilities</h2>
                  <p>Select a location to inspect its live bay layout and reserve a spot.</p>
                </div>
              </div>

              <LocationFilters
                stateOptions={stateOptions}
                districtOptions={districtOptions}
                selectedState={selectedState}
                selectedDistrict={selectedDistrict}
                searchQuery={searchQuery}
                onStateChange={(e) => {
                  setSelectedState(e.target.value);
                  setSelectedDistrict('ALL');
                }}
                onDistrictChange={(e) => setSelectedDistrict(e.target.value)}
                onSearchChange={(e) => setSearchQuery(e.target.value)}
              />
              {locationError && <div className="alert alert-error">{locationError}</div>}

              <div className="card-grid">
                {filteredLocations.map((loc) => (
                  <article key={loc.id} className="card location-card">
                    <div>
                      <div className="location-top">
                        <div>
                          <h3>{loc.locationName}</h3>
                          <div className="location-meta">
                            <span className="geo-tag">{loc.district || selectedDistrict}</span>
                            {loc.area && <span className="geo-tag">{loc.area}</span>}
                            {(!backendOnline || /^\[DEMO\]/i.test(loc.description || '')) && (
                              <span className="demo-tag">DEMO</span>
                            )}
                          </div>
                          <p className="location-address">{loc.address}</p>
                        </div>
                        <span className="price-badge">{formatRupees(loc.pricePerHour)}/hr</span>
                      </div>
                      <p className="location-desc">
                        {(loc.description || '').replace(/^\[DEMO\]\s*/i, '')}
                      </p>
                    </div>
                    <div className="location-footer">
                      <div className="slot-counters">
                        <span className="count-available">{loc.availableSlots ?? 0} available</span>
                        <span className="count-occupied">{loc.occupiedSlots ?? 0} occupied</span>
                        <span className="count-total">{loc.totalSlots ?? 0} total</span>
                      </div>
                      <button
                        type="button"
                        className="btn btn-primary btn-sm"
                        onClick={() => openLocationSlots(loc.id)}
                      >
                        Select Slot
                      </button>
                    </div>
                  </article>
                ))}
              </div>
              {filteredLocations.length === 0 && (
                <div className="card empty-locations">
                  No parking locations found for this state, district, or search.
                </div>
              )}

              <div className="feature-grid">
                <div className="card">
                  <div className="feature-icon">01</div>
                  <h4>Exact Bay Selection</h4>
                  <p>View every bay number and filter by EV charging, SUV, Compact, or Accessible.</p>
                </div>
                <div className="card">
                  <div className="feature-icon">02</div>
                  <h4>Overlap Protection</h4>
                  <p>Time-window checks prevent double bookings for your reserved hours.</p>
                </div>
                <div className="card">
                  <div className="feature-icon">03</div>
                  <h4>Instant Digital Pass</h4>
                  <p>Receive a unique booking code immediately after simulated checkout.</p>
                </div>
              </div>
            </section>
          </>
        )}

        {page === 'slots' && (
          <section className="container page-wrap">
            <div className="section-header">
              <div>
                <h2>Parking Slots &amp; Booking</h2>
                <p>Choose a facility, filter by time window or bay type, then confirm your slot.</p>
              </div>
            </div>

            <LocationFilters
              stateOptions={stateOptions}
              districtOptions={districtOptions}
              selectedState={selectedState}
              selectedDistrict={selectedDistrict}
              searchQuery={searchQuery}
              onStateChange={(e) => {
                setSelectedState(e.target.value);
                setSelectedDistrict('ALL');
              }}
              onDistrictChange={(e) => setSelectedDistrict(e.target.value)}
              onSearchChange={(e) => setSearchQuery(e.target.value)}
            />
            {locationError && <div className="alert alert-error">{locationError}</div>}

            <div className="card filters-bar">
              <div className="field">
                <label htmlFor="loc-select">Facility</label>
                <select
                  id="loc-select"
                  value={selectedLocationId}
                  onChange={(e) => {
                    setSelectedLocationId(Number(e.target.value));
                    setSelectedSlot(null);
                  }}
                >
                  {locations.map((loc) => (
                    <option key={loc.id} value={loc.id}>
                      {loc.locationName} ({formatRupees(loc.pricePerHour)}/hr)
                    </option>
                  ))}
                </select>
              </div>

              <div className="field">
                <label htmlFor="slot-date">Date</label>
                <input
                  id="slot-date"
                  type="date"
                  min={todayIso()}
                  value={bookingDate}
                  onChange={(e) => setBookingDate(e.target.value)}
                />
              </div>

              <div className="field">
                <label htmlFor="slot-entry">Entry</label>
                <input
                  id="slot-entry"
                  type="time"
                  value={entryTime}
                  onChange={(e) => setEntryTime(e.target.value)}
                />
              </div>

              <div className="field">
                <label htmlFor="slot-exit">Exit</label>
                <input
                  id="slot-exit"
                  type="time"
                  value={exitTime}
                  onChange={(e) => setExitTime(e.target.value)}
                />
              </div>

              <div className="field">
                <label htmlFor="type-filter">Bay Type</label>
                <select
                  id="type-filter"
                  value={slotTypeFilter}
                  onChange={(e) => setSlotTypeFilter(e.target.value)}
                >
                  {SLOT_TYPES.map((t) => (
                    <option key={t} value={t}>
                      {formatSlotType(t)}
                    </option>
                  ))}
                </select>
              </div>

              <div className="field">
                <label htmlFor="status-filter">Status</label>
                <select
                  id="status-filter"
                  value={slotStatusFilter}
                  onChange={(e) => setSlotStatusFilter(e.target.value)}
                >
                  <option value="ALL">ALL</option>
                  <option value="AVAILABLE">AVAILABLE</option>
                  <option value="RESERVED">RESERVED</option>
                  <option value="OCCUPIED">OCCUPIED</option>
                </select>
              </div>
            </div>

            <div className="booking-workspace">
              <div className="card">
                {availabilityError && <div className="alert alert-error">{availabilityError}</div>}
                <div className="section-header" style={{ marginBottom: '0.8rem' }}>
                  <div>
                    <h3 style={{ margin: 0 }}>{currentLocation?.locationName}</h3>
                    <p style={{ margin: '0.2rem 0 0', fontSize: '0.86rem' }}>
                      {currentLocation?.address}
                    </p>
                    {currentLocation &&
                      (!backendOnline || /^\[DEMO\]/i.test(currentLocation.description || '')) && (
                        <span className="demo-tag">DEMO DATA</span>
                      )}
                  </div>
                  <span className="price-badge">
                    {formatRupees(currentLocation?.pricePerHour)}/hr
                  </span>
                </div>

                <div className="legend">
                  <span className="legend-item">
                    <span className="legend-swatch swatch-available" /> Available
                  </span>
                  <span className="legend-item">
                    <span className="legend-swatch swatch-selected" /> Selected
                  </span>
                  <span className="legend-item">
                    <span className="legend-swatch swatch-reserved" /> Reserved
                  </span>
                  <span className="legend-item">
                    <span className="legend-swatch swatch-occupied" /> Occupied
                  </span>
                </div>

                <div className="slots-grid">
                  {currentSlots.map((slot) => {
                    const isWindowBlocked = slot.availableForWindow === false;
                    const effectiveStatus =
                      isWindowBlocked && slot.status === 'AVAILABLE' ? 'RESERVED' : slot.status;
                    const isAvailable = effectiveStatus === 'AVAILABLE';
                    const isSelected = selectedSlot?.id === slot.id;
                    const tileClass = isSelected ? 'selected' : effectiveStatus.toLowerCase();

                    return (
                      <button
                        key={slot.id}
                        type="button"
                        disabled={!isAvailable}
                        className={`slot-tile ${tileClass}`}
                        onClick={() => setSelectedSlot(slot)}
                      >
                        <div className="slot-num">{slot.slotNumber}</div>
                        <div className="slot-type">{formatSlotType(slot.slotType)}</div>
                        <span className="slot-status">
                          {isSelected ? 'SELECTED' : effectiveStatus}
                        </span>
                      </button>
                    );
                  })}
                </div>

                {currentSlots.length === 0 && (
                  <p style={{ color: 'var(--text-muted)', marginTop: '1rem' }}>
                    No bays match your current filters.
                  </p>
                )}
              </div>

              <aside className="card booking-panel">
                <h3 style={{ marginTop: 0 }}>Booking Checkout</h3>
                <div className="alert alert-info">
                  DEMO PAYMENT – NO REAL MONEY INVOLVED
                </div>

                {bookingFeedback && (
                  <div className={`alert alert-${bookingFeedback.type}`}>{bookingFeedback.text}</div>
                )}

                {!user && (
                  <div className="alert alert-info">
                    Sign in to reserve a bay.{' '}
                    <button
                      type="button"
                      className="btn btn-secondary btn-sm"
                      style={{ marginLeft: '0.4rem' }}
                      onClick={() => navigate('login')}
                    >
                      Go to Login
                    </button>
                  </div>
                )}

                <form className="form-grid" onSubmit={handleConfirmBooking}>
                  <div className="summary-box">
                    <div className="summary-row">
                      <span>Facility</span>
                      <strong>{currentLocation?.locationName}</strong>
                    </div>
                    <div className="summary-row">
                      <span>Selected Bay</span>
                      <strong>
                        {selectedSlot
                          ? `${selectedSlot.slotNumber} (${formatSlotType(selectedSlot.slotType)})`
                          : 'None selected'}
                      </strong>
                    </div>
                    <div className="summary-row">
                      <span>Schedule</span>
                      <strong>
                        {bookingDate} · {entryTime}–{exitTime}
                      </strong>
                    </div>
                    <div className="summary-row">
                      <span>Duration</span>
                      <strong>
                        {durationMinutes > 0
                          ? `${(durationMinutes / 60).toFixed(1)} hrs`
                          : 'Invalid window'}
                      </strong>
                    </div>
                    <div className="summary-row total">
                      <span>Total Amount</span>
                      <span>{formatRupees(estimatedTotal)}</span>
                    </div>
                  </div>

                  <div className="field">
                    <label htmlFor="vehicle-plate">Vehicle Plate (Optional)</label>
                    <input
                      id="vehicle-plate"
                      type="text"
                      placeholder="e.g., TS09AB1234"
                      value={vehiclePlate}
                      onChange={(e) => setVehiclePlate(e.target.value)}
                    />
                  </div>

                  <div className="field">
                    <label htmlFor="pay-method">Demo Payment Method</label>
                    <select
                      id="pay-method"
                      value={paymentMethod}
                      onChange={(e) => setPaymentMethod(e.target.value)}
                    >
                      {PAYMENT_METHODS.map((m) => (
                        <option key={m.value} value={m.value}>
                          {m.label}
                        </option>
                      ))}
                    </select>
                  </div>

                  <button
                    type="submit"
                    className="btn btn-primary btn-block"
                    disabled={bookingBusy || !selectedSlot || durationMinutes < 30}
                  >
                    {bookingBusy
                      ? 'Preparing Demo Payment...'
                      : `Pay Now ${formatRupees(estimatedTotal)}`}
                  </button>
                </form>
              </aside>
            </div>
          </section>
        )}

        {page === 'bookings' && (
          <section className="container page-wrap">
            <div className="section-header">
              <div>
                <h2>My Parking Bookings</h2>
                <p>Manage active reservations and review payment receipts.</p>
              </div>
              <button type="button" className="btn btn-primary" onClick={() => navigate('slots')}>
                + New Reservation
              </button>
            </div>

            {bookings.length === 0 ? (
              <div className="card">
                <p style={{ margin: 0, color: 'var(--text-muted)' }}>
                  You have no reservations yet. Browse parking slots to book your first bay.
                </p>
              </div>
            ) : (
              <div className="bookings-list">
                {bookings.map((b) => (
                  <article key={b.id} className="card booking-item">
                    <div>
                      <div style={{ display: 'flex', alignItems: 'center', gap: '0.6rem' }}>
                        <strong>Booking #{b.id}</strong>
                        <span>{b.bookingCode}</span>
                        <span className={`status-pill ${b.bookingStatus}`}>{b.bookingStatus}</span>
                      </div>
                      <div style={{ marginTop: '0.35rem', fontWeight: 600 }}>
                        {b.locationName} — Bay {b.slotNumber} ({formatSlotType(b.slotType)})
                      </div>
                      <div style={{ fontSize: '0.86rem', color: 'var(--text-muted)' }}>
                        {b.bookingDate} · {b.entryTime} to {b.exitTime} ·{' '}
                        {(computeDurationMinutes(b.entryTime, b.exitTime) / 60).toFixed(1)} hrs
                      </div>
                      <div style={{ fontSize: '0.86rem', color: 'var(--text-muted)' }}>
                        {b.payment?.paymentProvider === 'DEMO_SIMULATOR' ? (
                          <>
                            <span className="demo-tag">DEMO PAYMENT · NO REAL MONEY</span>
                            <span>
                              {b.payment.paymentStatus} via{' '}
                              {b.payment.paymentMethod?.replace('_', ' ') || 'Unknown method'}
                            </span>
                            {b.payment.transactionRef && ` · Ref ${b.payment.transactionRef}`}
                          </>
                        ) : b.payment?.paymentProvider === 'RAZORPAY_TEST' ? (
                          <>
                            {b.payment.paymentStatus} via {b.payment.paymentMethod?.replace('_', ' ') || 'Unknown method'}
                            {b.payment.transactionRef && ` · Ref ${b.payment.transactionRef}`}
                          </>
                        ) : (
                          <span className="demo-tag">
                            LEGACY DEMO PAYMENT
                          </span>
                        )}
                      </div>
                    </div>

                    <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
                      <strong style={{ fontSize: '1.1rem', color: 'var(--primary-dark)' }}>
                        {formatRupees(b.totalAmount)}
                      </strong>
                      {(b.bookingStatus === 'CONFIRMED' || b.bookingStatus === 'ACTIVE') && (
                        <button
                          type="button"
                          className="btn btn-danger btn-sm"
                          onClick={() => handleCancelBooking(b)}
                        >
                          Cancel
                        </button>
                      )}
                    </div>
                  </article>
                ))}
              </div>
            )}
          </section>
        )}

        {page === 'login' && (
          <section className="container page-wrap">
            <div className="card auth-wrapper">
              <div className="auth-tabs">
                <button
                  type="button"
                  className={`auth-tab ${authMode === 'login' ? 'active' : ''}`}
                  onClick={() => {
                    setAuthMode('login');
                    setAuthError('');
                  }}
                >
                  Sign In
                </button>
                <button
                  type="button"
                  className={`auth-tab ${authMode === 'register' ? 'active' : ''}`}
                  onClick={() => {
                    setAuthMode('register');
                    setAuthError('');
                  }}
                >
                  Create Account
                </button>
              </div>

              {authError && <div className="alert alert-error">{authError}</div>}

              <form className="form-grid" onSubmit={handleAuthSubmit}>
                {authMode === 'register' && (
                  <>
                    <div className="field">
                      <label htmlFor="auth-name">Full Name</label>
                      <input
                        id="auth-name"
                        type="text"
                        required
                        placeholder="Arjun Reddy"
                        value={authForm.name}
                        onChange={(e) => setAuthForm({ ...authForm, name: e.target.value })}
                      />
                    </div>
                    <div className="field">
                      <label htmlFor="auth-phone">Phone Number</label>
                      <input
                        id="auth-phone"
                        type="tel"
                        required
                        placeholder="+91-98765-43210"
                        value={authForm.phone}
                        onChange={(e) => setAuthForm({ ...authForm, phone: e.target.value })}
                      />
                    </div>
                  </>
                )}

                <div className="field">
                  <label htmlFor="auth-email">Email Address</label>
                  <input
                    id="auth-email"
                    type="email"
                    required
                    placeholder="name@parkease.in"
                    value={authForm.email}
                    onChange={(e) => setAuthForm({ ...authForm, email: e.target.value })}
                  />
                </div>

                <div className="field">
                  <label htmlFor="auth-password">Password</label>
                  <input
                    id="auth-password"
                    type="password"
                    required
                    minLength={6}
                    placeholder="Minimum 6 characters"
                    value={authForm.password}
                    onChange={(e) => setAuthForm({ ...authForm, password: e.target.value })}
                  />
                </div>

                <button type="submit" className="btn btn-primary btn-block" disabled={authBusy}>
                  {authBusy
                    ? 'Please wait...'
                    : authMode === 'login'
                      ? 'Sign In to ParkEase'
                      : 'Create ParkEase Account'}
                </button>

                {authMode === 'login' && (
                  <button
                    type="button"
                    className="btn btn-secondary btn-block"
                    onClick={() =>
                      setAuthForm({
                        ...authForm,
                        email: 'arjun@parkease.in',
                        password: 'User@123',
                      })
                    }
                  >
                    Fill Demo Driver Credentials
                  </button>
                )}
              </form>
            </div>
          </section>
        )}
      </main>

      <footer className="footer">
        <div className="container footer-inner">
          <span>© {new Date().getFullYear()} ParkEase — Intelligent Parking Space Management</span>
          <span>Vite + React Frontend · Spring Boot REST Backend</span>
        </div>
      </footer>

      {demoPaymentOrder && (
        <div className="demo-payment-backdrop">
          <section
            className="demo-payment-dialog"
            role="dialog"
            aria-modal="true"
            aria-labelledby="demo-payment-title"
          >
            <div className="demo-payment-header">
              <span className="demo-payment-icon" aria-hidden="true">₹</span>
              <div>
                <h2 id="demo-payment-title">ParkEase Demo Payment</h2>
                <p>DEMO PAYMENT – NO REAL MONEY INVOLVED</p>
              </div>
            </div>
            <div className="demo-payment-amount">
              <span>Amount due</span>
              <strong>{formatRupees(demoPaymentOrder.amount)}</strong>
            </div>
            <dl className="demo-payment-details">
              <div>
                <dt>Parking facility</dt>
                <dd>{demoPaymentOrder.locationName}</dd>
              </div>
              <div>
                <dt>Selected bay</dt>
                <dd>{demoPaymentOrder.slotNumber}</dd>
              </div>
              <div>
                <dt>Date &amp; time</dt>
                <dd>
                  {demoPaymentOrder.bookingDate} · {demoPaymentOrder.entryTime}–
                  {demoPaymentOrder.exitTime}
                </dd>
              </div>
            </dl>
            {bookingFeedback && (
              <div className="alert alert-error">{bookingFeedback.text}</div>
            )}
            <p className="demo-payment-prompt">
              Choose a result to simulate. Successful payments create a confirmed booking;
              failed payments do not.
            </p>
            <div className="demo-payment-actions">
              <button
                type="button"
                className="btn btn-success"
                disabled={bookingBusy}
                onClick={() => handleDemoPayment('SUCCESS')}
              >
                {bookingBusy ? 'Processing...' : 'Payment Successful'}
              </button>
              <button
                type="button"
                className="btn btn-danger"
                disabled={bookingBusy}
                onClick={() => handleDemoPayment('FAILED')}
              >
                Payment Failed
              </button>
            </div>
          </section>
        </div>
      )}
    </div>
  );
}
