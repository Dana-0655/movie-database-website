# 🧪 Quick Browser Testing Guide

## ⚡ Live Testing - 5 Minutes

### Prerequisites
- Start the backend server: `java -jar backend/target/*.jar`
- Open Live Server on `http://localhost:5500` (or your port)
- Open DevTools Console (F12)

---

## 🎯 Test Each Feature (2-3 minutes per feature)

### ✅ Test #1: Particle Background Animation (30 seconds)
**What to look for:** Blue glowing particles with connecting lines

```
1. Open http://localhost:5500/frontend/index.html
2. Look at the background
3. You should see:
   ✓ 80 small blue dots floating
   ✓ Cyan lines connecting nearby particles
   ✓ Particles bouncing off screen edges
4. Move your mouse around
5. Particles should respond to mouse position
6. Check Console: "Initialized 80 particles" log
```

**Success Indicator:**
```
✅ Particles visible and animated
✅ No console errors
✅ Smooth 60fps animation
```

---

### ✅ Test #2: Glowing Search Bar (30 seconds)
**What to look for:** Cyan glow effect and mic button pulse

```
1. Still on index.html
2. Click on the search input box
3. You should see:
   ✓ Search box border changes from blue to cyan
   ✓ Cyan glow shadow appears around box
   ✓ Smooth 0.3s transition
4. Click the mic button (🎤)
5. You should see:
   ✓ Red pulsing animation around button
   ✓ Pulsing effect lasts 3 seconds
   ✓ Pulse goes from 0 → 10px shadow → 0
```

**Success Indicator:**
```
✅ Blue → Cyan border on focus
✅ Glow box-shadow visible
✅ Mic button has red pulse animation
```

---

### ✅ Test #3: Skeleton Screens (Loading) (30 seconds)
**What to look for:** Gray shimmer cards while loading

```
1. Open DevTools → Network tab
2. Set throttling to "Fast 3G" (slow network)
3. Reload http://localhost:5500/frontend/index.html
4. You should see:
   ✓ 6 gray skeleton cards under "Trending Now"
   ✓ Gray cards have subtle shimmer animation
   ✓ Skeleton cards replace with real movie cards after 1-2s
   ✓ Same for "Top Rated Movies" section
5. Scroll down to see skeleton fade-in
6. Real cards appear smoothly
```

**Success Indicator:**
```
✅ Skeleton cards visible on load
✅ Shimmer animation smooth
✅ Real content loads and replaces skeletons
```

---

### ✅ Test #4: Scroll Animations (1 minute)
**What to look for:** Cards fade in + slide up as you scroll

```
1. Open http://localhost:5500/frontend/index.html
2. Scroll down slowly
3. Watch the "Trending Now" section:
   ✓ Movie cards start invisible at bottom
   ✓ As they enter viewport, they fade in + slide up
   ✓ Staggered delays (each card 0.1s apart)
   ✓ Animation triggers at ~10% visibility
4. Continue scrolling to "Top Rated" section
5. Same fade-in + slide-up effect
6. Scroll to "Features" section
   ✓ Feature cards also fade in + slide up
```

**Success Indicator:**
```
✅ Cards start: opacity 0, translateY(30px)
✅ Cards end: opacity 1, translateY(0)
✅ Animation triggers on scroll
✅ Staggered delays visible
```

---

### ✅ Test #5: 3D Movie Carousel (1 minute)
**What to look for:** 3D rotating movie posters

```
1. Still on http://localhost:5500/frontend/index.html
2. Find the "Featured Carousel" section (below hero)
3. You should see:
   ✓ One large movie poster in center
   ✓ Faded posters on left and right sides
   ✓ Navigation buttons (❮ and ❯)
4. Click the right arrow (❯)
5. You should see:
   ✓ Center poster rotates away (rotateY)
   ✓ Left poster moves to center (with scale-up)
   ✓ New poster appears on right
   ✓ Smooth 0.6s transition
6. Click left arrow (❮)
7. Carousel rotates in opposite direction
8. Click poster to go to movie detail page
```

**Success Indicator:**
```
✅ Carousel visible with 3+ movie posters
✅ 3D rotation effect visible
✅ Navigation arrows work smoothly
✅ Center poster larger than sides
```

---

### ✅ Test #6: 3D Card Flip (Search Results) (1 minute)
**What to look for:** Movie cards flip 3D on hover

```
1. Open http://localhost:5500/frontend/search.html
2. Enter search: "Inception"
3. Wait for results
4. You should see:
   ✓ Animated skeleton screens load first
   ✓ Movie cards fade in + slide up
   ✓ Results display with cyan 3D card styling
5. Hover over any movie card
6. You should see:
   ✓ Card front (poster) shows movie image
   ✓ On hover: Card rotates/scales with 3D effect
   ✓ Card appears to tilt with cubic-bezier easing
   ✓ Shows depth with shadow
7. Move off card
8. Card smoothly returns to normal position
```

**Success Indicator:**
```
✅ Skeleton cards load first
✅ Cards fade in on scroll
✅ 3D tilt effect on hover
✅ Smooth cubic-bezier transition (0.8s)
✅ No janky animations
```

---

## 🔍 Console Checks

Open DevTools Console (F12) and verify:

```javascript
// Should see these logs:
✅ "🚀 Initializing analytics dashboard..."
✅ "Initialized 80 particles"
✅ "✓ Found X results in Xms"
✅ "✓ Analytics refreshed"

// Should NOT see errors:
❌ "Uncaught TypeError"
❌ "Cannot read property of undefined"
❌ "Particle canvas not found"
```

---

## 🎬 Performance Check

### Frame Rate Test (60fps expected)

```
1. Open DevTools → Performance tab
2. Click record
3. Scroll through page quickly
4. Stop recording
5. Check FPS graph:
   ✅ Green line = 60fps (smooth)
   ⚠️ Yellow/red = dropped frames
```

### Animation Smoothness

- **Particles:** Smooth floating → ✅
- **Scroll animations:** Smooth fade-in → ✅
- **Card hover:** Smooth 3D tilt → ✅
- **Carousel rotation:** Smooth transition → ✅

---

## 📱 Mobile Testing

Test on mobile device or Chrome DevTools mobile emulation:

```
1. DevTools → Toggle Device Toolbar (Ctrl+Shift+M)
2. Select iPhone 12 or similar
3. Reload page
4. Check:
   ✅ Particles still visible (reduced from 80 → 40)
   ✅ 3D card flip DISABLED on mobile (no rotateY)
   ✅ Scroll animations still work
   ✅ Search bar still glows
   ✅ Skeleton screens still animate
   ✅ Carousel arrows still clickable
   ✅ Touch scrolling smooth
```

---

## 🐛 Troubleshooting

### Problem: No particles visible
**Solution:**
```
1. Check canvas ID is "particles" not "particleCanvas"
2. Open DevTools Console
3. Type: document.getElementById('particles')
4. Should find canvas element
5. Check particles.js loaded: check Network tab
```

### Problem: 3D card flip not working
**Solution:**
```
1. Make sure on search.html, not search page
2. Perform search first
3. Hover over card (not click)
4. If still not working, check CSS:
   - Browser might not support CSS 3D
   - Try Chrome/Edge instead of Firefox
```

### Problem: Scroll animations not triggering
**Solution:**
```
1. Scroll slowly (animations trigger at 10% visibility)
2. Make sure DevTools not blocking scrolling
3. Check IntersectionObserver supported:
   - Type in console: 'IntersectionObserver' in window
   - Should return: true
```

### Problem: Skeleton screens not showing
**Solution:**
```
1. Throttle network: DevTools → Network → Fast 3G
2. Reload page
3. Skeleton should appear while loading
4. If no API data, backend server might be down
5. Check backend running: curl http://localhost:8081/api/health
```

---

## ✅ Final Checklist

After testing all features, verify:

```
□ Particle background animated on all pages
□ Search bar glows cyan on focus
□ Mic button pulses red on click
□ Skeleton screens visible while loading
□ Skeleton shimmer animation smooth
□ Movie cards fade in on scroll
□ Feature cards fade in on scroll
□ Featured carousel rotates smoothly with 3D effect
□ Carousel arrows navigate correctly
□ Search results load with skeleton placeholder
□ 3D card hover tilt effect visible on search results
□ No console errors
□ 60fps animation performance
□ Mobile version has reduced particles (40 not 80)
□ All pages responsive at 768px breakpoint
```

---

## 🎉 All Features Working?

If all tests pass:
```
✅ Canvas Particle Background - WORKING
✅ CSS 3D Card Flip - WORKING
✅ Glowing Search Bar - WORKING
✅ CSS Scroll Animations - WORKING
✅ Movie Poster Carousel - WORKING
✅ Loading Skeleton Screens - WORKING

🟢 STATUS: PRODUCTION READY
```

---

*Testing Guide - March 2026*
