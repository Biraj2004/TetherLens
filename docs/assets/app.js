(() => {
  // Smooth scroll-to-top when clicking brand icon/logo
  const brandTopLink = document.getElementById('brandTopLink');
  brandTopLink?.addEventListener('click', (e) => {
    e.preventDefault();
    if (menuOpen) setMenuState(false);
    window.scrollTo({ top: 0, behavior: 'smooth' });
    if (window.location.hash) {
      history.replaceState(null, '', window.location.pathname + window.location.search);
    }
  });

  // Mobile Opaque Drawer with true background scroll lock & zero layout shift
  const mobileMenuBtn = document.getElementById('mobileMenuBtn');
  const mobileNav = document.getElementById('mobileNav');
  const navLinks = document.querySelectorAll('.mobile-nav-link');
  const drawerSecondaryLinks = document.querySelectorAll('#mobileNav a[href$=".html"], #mobileNav a[target="_blank"]');
  let menuOpen = false;
  let lockedScrollY = 0;

  function lockBodyScroll() {
    lockedScrollY = window.scrollY || window.pageYOffset || 0;
    document.documentElement.classList.add('nav-scroll-locked');
    document.body.style.top = `-${lockedScrollY}px`;
    document.body.classList.add('nav-scroll-locked');
  }

  function unlockBodyScroll(skipRestore = false) {
    document.documentElement.classList.remove('nav-scroll-locked');
    document.body.classList.remove('nav-scroll-locked');
    document.body.style.top = '';
    if (!skipRestore) {
      const prevBehavior = document.documentElement.style.scrollBehavior;
      document.documentElement.style.scrollBehavior = 'auto';
      window.scrollTo(0, lockedScrollY);
      document.documentElement.style.scrollBehavior = prevBehavior;
    }
  }

  function setMenuState(open, { targetHash = null } = {}) {
    if (!mobileNav || !mobileMenuBtn || open === menuOpen) return;
    menuOpen = open;
    mobileMenuBtn.setAttribute('aria-expanded', String(open));
    mobileNav.setAttribute('aria-hidden', String(!open));

    if (open) {
      lockBodyScroll();
      mobileNav.scrollTop = 0;
      mobileNav.classList.remove('pointer-events-none', 'opacity-0');
      mobileNav.classList.add('pointer-events-auto', 'opacity-100', 'is-open');
    } else {
      mobileNav.classList.add('pointer-events-none', 'opacity-0');
      mobileNav.classList.remove('pointer-events-auto', 'opacity-100', 'is-open');
      unlockBodyScroll(Boolean(targetHash));
      if (targetHash) {
        const targetEl = document.querySelector(targetHash);
        if (targetEl) {
          // Restore position first then smoothly scroll to section anchor
          const prevBehavior = document.documentElement.style.scrollBehavior;
          document.documentElement.style.scrollBehavior = 'auto';
          window.scrollTo(0, lockedScrollY);
          document.documentElement.style.scrollBehavior = prevBehavior;
          requestAnimationFrame(() => {
            targetEl.scrollIntoView({ behavior: 'smooth', block: 'start' });
            history.replaceState(null, '', targetHash);
          });
        }
      }
    }
  }

  mobileMenuBtn?.addEventListener('click', () => setMenuState(!menuOpen));

  navLinks.forEach((link) => {
    link.addEventListener('click', (e) => {
      const href = link.getAttribute('href');
      if (href && href.startsWith('#')) {
        e.preventDefault();
        setMenuState(false, { targetHash: href });
      } else {
        setMenuState(false);
      }
    });
  });

  drawerSecondaryLinks.forEach((link) => {
    link.addEventListener('click', () => setMenuState(false));
  });

  // Prevent touch/wheel bleed-through when drawer does not need internal scrolling
  mobileNav?.addEventListener(
    'touchmove',
    (e) => {
      if (!menuOpen) return;
      if (mobileNav.scrollHeight <= mobileNav.clientHeight) {
        e.preventDefault();
      }
    },
    { passive: false }
  );

  mobileNav?.addEventListener(
    'wheel',
    (e) => {
      if (!menuOpen) return;
      if (mobileNav.scrollHeight <= mobileNav.clientHeight) {
        e.preventDefault();
      }
    },
    { passive: false }
  );

  document.addEventListener('keydown', (e) => {
    if (e.key === 'Escape' && menuOpen) setMenuState(false);
  });

  // Auto-close mobile drawer if viewport expands past md breakpoint
  const desktopQuery = window.matchMedia('(min-width: 768px)');
  desktopQuery.addEventListener?.('change', (e) => {
    if (e.matches && menuOpen) setMenuState(false);
  });

  // Scroll Interpolation via IntersectionObserver
  const revealNodes = document.querySelectorAll('.reveal-on-scroll');
  if ('IntersectionObserver' in window) {
    const observer = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add('is-visible');
            observer.unobserve(entry.target);
          }
        });
      },
      { threshold: 0.1, rootMargin: '0px 0px -24px 0px' }
    );
    revealNodes.forEach((node) => observer.observe(node));
  } else {
    revealNodes.forEach((node) => node.classList.add('is-visible'));
  }

  function triggerPanelSettle(el) {
    if (!el) return;
    el.classList.remove('panel-settle');
    void el.offsetWidth;
    el.classList.add('panel-settle');
  }

  // Live USB Wire Console
  const simCardBody = document.getElementById('simCardBody');
  const simStuckBtn = document.getElementById('simStuckBtn');
  const simFixedBtn = document.getElementById('simFixedBtn');
  const wireDot = document.getElementById('wireDot');
  let currentWireMode = null;

  function renderWire(mode, animate = false) {
    if (!simCardBody || mode === currentWireMode) return;
    currentWireMode = mode;
    const isFixed = mode === 'fixed';

    if (wireDot) {
      wireDot.className = isFixed
        ? 'h-2 w-2 rounded-full bg-emerald-600 transition-colors'
        : 'h-2 w-2 rounded-full bg-amber-600 transition-colors';
    }

    if (simStuckBtn && simFixedBtn) {
      simStuckBtn.setAttribute('aria-pressed', String(!isFixed));
      simFixedBtn.setAttribute('aria-pressed', String(isFixed));
      simStuckBtn.className = isFixed
        ? 'rounded-full px-3 py-1 text-ink-muted transition-colors hover:text-ink'
        : 'rounded-full bg-white px-3 py-1 text-amber-800 ring-1 ring-slate-900/[0.06] transition-colors';
      simFixedBtn.className = isFixed
        ? 'rounded-full bg-white px-3 py-1 text-emerald-700 ring-1 ring-slate-900/[0.06] transition-colors'
        : 'rounded-full px-3 py-1 text-ink-muted transition-colors hover:text-ink';
    }

    simCardBody.innerHTML = isFixed
      ? `
        <div class="rounded-2xl border border-emerald-700/15 bg-emerald-50/75 p-4">
          <div class="flex items-center justify-between gap-2">
            <span class="text-xs font-semibold text-emerald-800">Link Healthy</span>
            <span class="font-mono text-xs font-medium text-emerald-700 tabular-nums">PID_600B | RNDIS</span>
          </div>
          <p class="mt-2 text-sm font-semibold text-ink">USB tethering active on rndis0</p>
          <p class="mt-1 text-xs leading-relaxed text-ink-secondary">Windows automatically binds Remote NDIS Internet Sharing Device with a valid DHCP lease and gateway.</p>
        </div>
        <div class="grid grid-cols-2 gap-2.5 font-mono text-xs">
          <div class="rounded-xl border border-slate-900/[0.07] bg-paper p-3">
            <div class="text-[11px] text-ink-muted">USB Descriptor</div>
            <div class="mt-1 font-medium text-emerald-700">Class E0/01/03</div>
          </div>
          <div class="rounded-xl border border-slate-900/[0.07] bg-paper p-3">
            <div class="text-[11px] text-ink-muted">Windows Adapter</div>
            <div class="mt-1 font-medium text-emerald-700">Ethernet UP</div>
          </div>
          <div class="rounded-xl border border-slate-900/[0.07] bg-paper p-3">
            <div class="text-[11px] text-ink-muted">USB_STATE</div>
            <div class="mt-1 font-medium text-ink">rndis=true</div>
          </div>
          <div class="rounded-xl border border-slate-900/[0.07] bg-paper p-3">
            <div class="text-[11px] text-ink-muted">Local Gateway</div>
            <div class="mt-1 font-medium text-ink tabular-nums">192.168.42.129</div>
          </div>
        </div>
      `
      : `
        <div class="rounded-2xl border border-amber-700/15 bg-amber-50/80 p-4">
          <div class="flex items-center justify-between gap-2">
            <span class="text-xs font-semibold text-amber-800">Phone OS / Carrier Stall</span>
            <span class="font-mono text-xs font-medium text-amber-800 tabular-nums">PID_6012 | MTP</span>
          </div>
          <p class="mt-2 text-sm font-semibold text-ink">Phone stayed in MTP / Charging mode</p>
          <p class="mt-1 text-xs leading-relaxed text-ink-secondary">Android logged startTethering(), but left sys.usb.config off RNDIS. Windows receives zero network descriptors.</p>
        </div>
        <div class="grid grid-cols-2 gap-2.5 font-mono text-xs">
          <div class="rounded-xl border border-slate-900/[0.07] bg-paper p-3">
            <div class="text-[11px] text-ink-muted">USB Descriptor</div>
            <div class="mt-1 font-medium text-rose-700">06/01 MTP + CD</div>
          </div>
          <div class="rounded-xl border border-slate-900/[0.07] bg-paper p-3">
            <div class="text-[11px] text-ink-muted">Windows Adapter</div>
            <div class="mt-1 font-medium text-ink-muted">None emitted</div>
          </div>
          <div class="rounded-xl border border-slate-900/[0.07] bg-paper p-3">
            <div class="text-[11px] text-ink-muted">USB_STATE</div>
            <div class="mt-1 font-medium text-amber-800">rndis=false</div>
          </div>
          <div class="rounded-xl border border-slate-900/[0.07] bg-paper p-3">
            <div class="text-[11px] text-ink-muted">Carrier Config</div>
            <div class="mt-1 font-medium text-ink">provisioningApp=[]</div>
          </div>
        </div>
      `;
    if (animate) triggerPanelSettle(simCardBody);
  }

  simStuckBtn?.addEventListener('click', () => renderWire('stuck', true));
  simFixedBtn?.addEventListener('click', () => renderWire('fixed', true));
  renderWire('stuck', false);

  // Interactive Root-Cause Troubleshooter
  const symptoms = {
    mtp: {
      badge: 'Layer 01 | Phone OS / Carrier Entitlement',
      badgeClass: 'bg-amber-50 text-amber-800 ring-1 ring-amber-700/15',
      title: 'Phone never switched its USB controller to RNDIS or NCM',
      body: 'Your cable and Windows drivers are fine. On some Android 14 to 16 OEM builds (such as OriginOS or Funtouch OS), tapping USB tethering stalls on carrier entitlement checks while leaving MTP active.',
      steps: [
        'Enable Mobile Data first, unplug the USB cable, unlock the phone, and reconnect without tapping File Transfer.',
        'Open USB Preferences and tap USB tethering under Use USB for (keep USB controlled by on Connected device).',
        'If the switch still refuses to flip, use TetherLens + optional Shizuku (no root) or run Win_Fix_And_Enable_USB_Tethering.bat --adb.'
      ]
    },
    role: {
      badge: 'Layer 02 | USB Host Role Negotiation',
      badgeClass: 'bg-blue-50 text-accent ring-1 ring-blue-700/15',
      title: '"USB controlled by" must remain on Connected device',
      body: 'Selecting This device under USB controlled by asks the phone to act as a USB OTG host. Laptop USB ports are host-only, so Android rejects the swap with "Could not switch".',
      steps: [
        'Leave USB controlled by on Connected device.',
        'Select USB tethering in the Use USB for list directly below it.',
        'Confirm TetherLens reports rndis=true or ncm=true.'
      ]
    },
    win10ncm: {
      badge: 'Layer 03 | Windows 10 Build 19045 Driver Gap',
      badgeClass: 'bg-teal-50 text-teal-800 ring-1 ring-teal-700/15',
      title: 'Generic CDC-NCM requires binding UsbNcm Host Device on Windows 10',
      body: 'Windows 10 Build 19045 comments out USB\\Class_02&SubClass_0d&Prot_00 in usbncm.inf, leaving phones that enumerate CDC-NCM with a yellow warning symbol in Device Manager.',
      steps: [
        'Open Device Manager (devmgmt.msc), right-click CDC NCM or Unknown Device, and select Update driver.',
        'Choose Browse my computer, then Let me pick from a list, then Network adapters, then Microsoft.',
        'Select UsbNcm Host Device (or run Win_Fix_And_Enable_USB_Tethering.bat --auto).'
      ]
    },
    nointernet: {
      badge: 'Layer 04 | Upstream, VPN & DHCP Routing',
      badgeClass: 'bg-rose-50 text-rose-800 ring-1 ring-rose-700/15',
      title: 'Network adapter is up, yet traffic is blocked or lacks DHCP',
      body: 'Either the phone has no active mobile data or Wi-Fi upstream, or an active VPN kill-switch (for example ExpressVPN Network Lock) blocks the new USB subnet.',
      steps: [
        'Confirm Mobile Data or Wi-Fi browsing works directly on the phone.',
        'Pause any active VPN or firewall kill-switch on both the phone and laptop.',
        'Run Win_Fix_And_Enable_USB_Tethering.bat (Option 3) to renew DHCP and ping the phone gateway.'
      ]
    }
  };

  const symptomButtons = document.querySelectorAll('.symptom-btn');
  const symptomResult = document.getElementById('symptomResult');
  let currentSymptomKey = null;

  function renderSymptom(key, animate = false) {
    const data = symptoms[key];
    if (!data || !symptomResult || key === currentSymptomKey) return;
    currentSymptomKey = key;

    symptomButtons.forEach((btn) => {
      const active = btn.getAttribute('data-symptom') === key;
      btn.setAttribute('aria-pressed', String(active));
      btn.className = active
        ? 'symptom-btn rounded-2xl border border-accent bg-blue-50/70 p-4 text-left shadow-xs transition-[background-color,border-color,box-shadow,transform] duration-150 active:scale-[0.99]'
        : 'symptom-btn rounded-2xl border border-slate-900/10 bg-paper p-4 text-left transition-[background-color,border-color,box-shadow,transform] duration-150 hover:border-blue-300 hover:bg-white active:scale-[0.99]';
    });

    symptomResult.innerHTML = `
      <span class="inline-flex items-center rounded-full px-3 py-1 text-xs font-medium ${data.badgeClass}">${data.badge}</span>
      <h3 class="mt-3.5 text-lg font-semibold tracking-tight text-ink sm:text-xl">${data.title}</h3>
      <p class="mt-2 text-sm leading-relaxed text-ink-secondary [overflow-wrap:anywhere]">${data.body}</p>
      <ol class="mt-5 space-y-3 border-t border-slate-900/[0.06] pt-4 text-sm text-ink">
        ${data.steps
          .map(
            (s, idx) =>
              `<li class="flex min-w-0 items-start gap-3"><span class="inline-flex h-5 w-5 shrink-0 items-center justify-center rounded-full bg-white font-mono text-[11px] font-medium text-ink ring-1 ring-slate-900/10">${idx + 1}</span><span class="min-w-0 flex-1 text-ink-secondary [overflow-wrap:anywhere]">${s}</span></li>`
          )
          .join('')}
      </ol>
    `;
    if (animate) triggerPanelSettle(symptomResult);
  }

  symptomButtons.forEach((btn) => {
    btn.addEventListener('click', () => renderSymptom(btn.getAttribute('data-symptom'), true));
  });
  renderSymptom('mtp', false);

  // Granular Sequential Checklists
  const guidesData = {
    vivo: [
      { n: '01', t: 'Unlock Phone and Enable Mobile Data', d: 'OriginOS and Funtouch OS verify carrier entitlement before enabling RNDIS. Make sure SIM data is active.' },
      { n: '02', t: 'Ignore the File Transfer Popup', d: 'Unplug and replug the USB cable while unlocked. Tapping File Transfer locks Vivo onto MTP plus virtual CD-ROM (PID_6012).' },
      { n: '03', t: 'Keep Connected Device Selected', d: 'In USB Preferences, keep host control on Connected device and select USB tethering under Use USB for.' },
      { n: '04', t: 'Optional Shizuku or ADB Helper', d: 'If Android 16 carrier configuration still ignores the toggle, pair optional Shizuku inside TetherLens or run the Windows --adb assistant.' }
    ],
    android: [
      { n: '01', t: 'Turn Off Conflicting Hotspots', d: 'Disable Wi-Fi Hotspot or Wi-Fi Direct first on One UI, ColorOS, or HyperOS so the tether interface can initialize cleanly.' },
      { n: '02', t: 'Use a Direct Motherboard USB Port', d: 'Avoid passive unpowered USB hubs when enumerating RNDIS or CDC-NCM descriptors.' },
      { n: '03', t: 'Verify in TetherLens Diagnose', d: 'Confirm USB_STATE displays rndis=true or ncm=true and an active interface before editing PC network adapters.' },
      { n: '04', t: 'Pause Always-On Phone VPN', d: 'Android VPN profiles with block-without-VPN rules can drop tethered downstream traffic.' }
    ],
    windows: [
      { n: '01', t: 'Confirm Phone Left MTP First', d: 'Windows cannot create an adapter if Device Manager only sees Portable Devices (MTP). Check TetherLens first.' },
      { n: '02', t: 'Run Rule-Based Recovery (.bat)', d: 'Run Win_Fix_And_Enable_USB_Tethering.bat to start PlugPlay, DeviceInstall, DsmSvc, Dhcp and disable USB Selective Suspend.' },
      { n: '03', t: 'Bind UsbNcm Host Device on Windows 10', d: 'If Device Manager flags an Unknown CDC NCM device, select Microsoft then UsbNcm Host Device manually.' },
      { n: '04', t: 'Inspect Desktop VPN Kill-Switches', d: 'Disconnect ExpressVPN Network Lock or strict firewall zones, or refresh adapters inside HypoMux.' }
    ]
  };

  const guideTabs = document.querySelectorAll('.guide-tab');
  const guidePanel = document.getElementById('guidePanel');
  let currentGuideKey = null;

  function renderGuide(key, animate = false) {
    const items = guidesData[key];
    if (!items || !guidePanel || key === currentGuideKey) return;
    currentGuideKey = key;

    guideTabs.forEach((tab) => {
      const active = tab.getAttribute('data-guide') === key;
      tab.setAttribute('aria-pressed', String(active));
      tab.className = active
        ? 'guide-tab btn-pill shrink-0 whitespace-nowrap rounded-full bg-ink px-4 py-2 text-xs font-medium text-white'
        : 'guide-tab btn-pill shrink-0 whitespace-nowrap rounded-full border border-slate-900/10 bg-white px-4 py-2 text-xs font-medium text-ink-secondary hover:text-ink';
    });

    guidePanel.innerHTML = items
      .map(
        (item) => `
      <div class="bezel-outer-sm">
        <div class="bezel-inner-sm h-full p-5">
          <div class="flex min-w-0 items-start gap-3.5">
            <span class="inline-flex h-7 w-7 shrink-0 items-center justify-center rounded-full border border-slate-900/10 bg-paper font-mono text-[11px] font-medium text-ink">${item.n}</span>
            <div class="min-w-0 flex-1">
              <h3 class="text-base font-semibold text-ink">${item.t}</h3>
              <p class="mt-1.5 text-sm leading-relaxed text-ink-secondary [overflow-wrap:anywhere]">${item.d}</p>
            </div>
          </div>
        </div>
      </div>`
      )
      .join('');
    if (animate) triggerPanelSettle(guidePanel);
  }

  guideTabs.forEach((tab) => {
    tab.addEventListener('click', () => renderGuide(tab.getAttribute('data-guide'), true));
  });
  renderGuide('vivo', false);

  // Clipboard helpers for both Windows CLI commands
  function bindCopy(btnId, textId) {
    const btn = document.getElementById(btnId);
    const target = document.getElementById(textId);
    btn?.addEventListener('click', async () => {
      if (!target) return;
      try {
        await navigator.clipboard.writeText(target.textContent.trim());
        btn.textContent = 'Copied';
        setTimeout(() => {
          btn.textContent = 'Copy';
        }, 1800);
      } catch {
        btn.textContent = 'Select';
      }
    });
  }

  bindCopy('copyCmdBtn', 'winCmdText');
  bindCopy('copyAdbCmdBtn', 'winAdbCmdText');
})();
