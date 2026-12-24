(() => {
  // Mobile navigation toggle
  const mobileMenuBtn = document.getElementById('mobileMenuBtn');
  const mobileNav = document.getElementById('mobileNav');
  if (mobileMenuBtn && mobileNav) {
    mobileMenuBtn.addEventListener('click', () => {
      const open = mobileNav.classList.toggle('hidden') === false;
      mobileMenuBtn.setAttribute('aria-expanded', String(open));
    });
    mobileNav.querySelectorAll('a').forEach((link) => {
      link.addEventListener('click', () => {
        mobileNav.classList.add('hidden');
        mobileMenuBtn.setAttribute('aria-expanded', 'false');
      });
    });
  }

  // Live USB Wire Simulator
  const simCardBody = document.getElementById('simCardBody');
  const simStuckBtn = document.getElementById('simStuckBtn');
  const simFixedBtn = document.getElementById('simFixedBtn');

  function renderWire(mode) {
    if (!simCardBody) return;
    const isFixed = mode === 'fixed';
    if (simStuckBtn && simFixedBtn) {
      simStuckBtn.className = isFixed
        ? 'rounded-full px-3 py-1 text-slate-600 transition hover:text-slate-900'
        : 'rounded-full bg-white px-3 py-1 text-amber-800 shadow-xs transition';
      simFixedBtn.className = isFixed
        ? 'rounded-full bg-white px-3 py-1 text-emerald-700 shadow-xs transition'
        : 'rounded-full px-3 py-1 text-slate-600 transition hover:text-slate-900';
    }

    simCardBody.innerHTML = isFixed
      ? `
        <div class="rounded-2xl border border-emerald-500/30 bg-emerald-50/80 p-4">
          <div class="flex items-center justify-between">
            <span class="text-xs font-bold text-emerald-800">Link Healthy</span>
            <span class="font-mono text-xs font-semibold text-emerald-700">PID_600B • RNDIS</span>
          </div>
          <p class="mt-2 text-sm font-bold text-slate-900">USB Tethering is active (rndis0 UP)</p>
          <p class="mt-1 text-xs text-slate-600">Windows auto-binds Remote NDIS based Internet Sharing Device with DHCP IP &amp; gateway.</p>
        </div>
        <div class="grid grid-cols-2 gap-2.5 font-mono text-xs">
          <div class="rounded-xl border border-slate-200 bg-white/85 p-3">
            <div class="text-[11px] text-slate-500">USB Interfaces</div>
            <div class="mt-1 font-semibold text-emerald-700">Class E0/01/03</div>
          </div>
          <div class="rounded-xl border border-slate-200 bg-white/85 p-3">
            <div class="text-[11px] text-slate-500">Windows NIC</div>
            <div class="mt-1 font-semibold text-emerald-700">Ethernet UP</div>
          </div>
        </div>
      `
      : `
        <div class="rounded-2xl border border-amber-500/30 bg-amber-50/85 p-4">
          <div class="flex items-center justify-between">
            <span class="text-xs font-bold text-amber-800">Phone OS / Carrier Stall</span>
            <span class="font-mono text-xs font-semibold text-amber-800">PID_6012 • MTP</span>
          </div>
          <p class="mt-2 text-sm font-bold text-slate-900">Phone stayed in MTP / Charging mode</p>
          <p class="mt-1 text-xs text-slate-600">Android logged startTethering(), but kept sys.usb.config off RNDIS. Windows receives zero network descriptors.</p>
        </div>
        <div class="grid grid-cols-2 gap-2.5 font-mono text-xs">
          <div class="rounded-xl border border-slate-200 bg-white/85 p-3">
            <div class="text-[11px] text-slate-500">USB Interfaces</div>
            <div class="mt-1 font-semibold text-rose-700">06/01 MTP + CD</div>
          </div>
          <div class="rounded-xl border border-slate-200 bg-white/85 p-3">
            <div class="text-[11px] text-slate-500">Windows NIC</div>
            <div class="mt-1 font-semibold text-slate-500">None emitted</div>
          </div>
        </div>
      `;
  }

  simStuckBtn?.addEventListener('click', () => renderWire('stuck'));
  simFixedBtn?.addEventListener('click', () => renderWire('fixed'));
  renderWire('stuck');

  // Interactive Troubleshooter
  const symptoms = {
    mtp: {
      badge: 'Phone OS / Carrier Entitlement',
      badgeClass: 'bg-amber-100 text-amber-800',
      title: 'Phone never switched its USB chip to RNDIS/NCM',
      body: 'Your cable and Windows drivers are fine. On some Android 14–16 OEM builds (like OriginOS / Funtouch OS), tapping USB tethering stalls on carrier entitlement checks while leaving MTP active.',
      steps: [
        'Turn Mobile Data ON first, unplug the cable, unlock the phone, and plug back in WITHOUT tapping File Transfer.',
        'Open USB Preferences and tap USB tethering directly under "Use USB for" (keep "USB controlled by" on Connected device).',
        'If it still refuses to flip, install TetherLens + optional Shizuku (no root) to trigger RNDIS in 1 tap.'
      ]
    },
    role: {
      badge: 'Expected USB Host Behavior',
      badgeClass: 'bg-blue-100 text-blue-800',
      title: '"USB controlled by" must stay on Connected device',
      body: 'Switching "USB controlled by" to "This device" asks the phone to act as a USB OTG host. Windows and Mac laptop ports are host-only, so Android rejects the swap with "Could not switch".',
      steps: [
        'Leave "USB controlled by" set to Connected device.',
        'Select "USB tethering" in the "Use USB for" list directly below it.',
        'Verify TetherLens shows rndis=true or ncm=true.'
      ]
    },
    win10ncm: {
      badge: 'Windows 10 Build 19045 Driver Gap',
      badgeClass: 'bg-teal-100 text-teal-800',
      title: 'Generic CDC-NCM needs a 2-click inbox driver bind on Windows 10',
      body: 'Microsoft commented out USB\\Class_02&SubClass_0d&Prot_00 in Windows 10 usbncm.inf, so phones using CDC-NCM appear with a yellow warning triangle.',
      steps: [
        'Open Device Manager (devmgmt.msc) -> right-click the CDC NCM / Unknown device -> Update driver.',
        'Choose Browse my computer -> Let me pick from a list -> Network adapters -> Microsoft.',
        'Select "UsbNcm Host Device" (or run Win_Fix_And_Enable_USB_Tethering.bat).'
      ]
    },
    nointernet: {
      badge: 'Upstream / VPN / DHCP Routing',
      badgeClass: 'bg-rose-100 text-rose-800',
      title: 'Adapter is Up, but packets are blocked or missing DHCP',
      body: 'Either the phone has no active cellular/Wi-Fi upstream, or a desktop/mobile VPN kill-switch (such as ExpressVPN Network Lock) is blocking the new USB subnet.',
      steps: [
        'Confirm Mobile Data is enabled and working on the phone itself.',
        'Temporarily pause any active VPN on both the phone and laptop.',
        'Run Win_Fix_And_Enable_USB_Tethering.bat (Option 3) to renew DHCP and ping the phone gateway.'
      ]
    }
  };

  const symptomButtons = document.querySelectorAll('.symptom-btn');
  const symptomResult = document.getElementById('symptomResult');

  function renderSymptom(key) {
    const data = symptoms[key];
    if (!data || !symptomResult) return;
    symptomButtons.forEach((btn) => {
      const active = btn.getAttribute('data-symptom') === key;
      btn.className = active
        ? 'symptom-btn rounded-2xl border border-blue-600 bg-blue-50/90 p-4 text-left transition'
        : 'symptom-btn rounded-2xl border border-slate-200 bg-white/80 p-4 text-left transition hover:border-blue-300';
    });

    symptomResult.innerHTML = `
      <span class="inline-block rounded-full px-3 py-1 text-xs font-bold ${data.badgeClass}">${data.badge}</span>
      <h3 class="mt-3 text-lg font-extrabold text-slate-900">${data.title}</h3>
      <p class="mt-2 text-sm leading-relaxed text-slate-600">${data.body}</p>
      <ol class="mt-4 space-y-2 text-sm text-slate-800">
        ${data.steps.map((s, idx) => `<li class="flex gap-2.5"><span class="inline-flex h-5 w-5 shrink-0 items-center justify-center rounded-full bg-blue-100 text-xs font-bold text-blue-800">${idx + 1}</span><span>${s}</span></li>`).join('')}
      </ol>
    `;
  }

  symptomButtons.forEach((btn) => {
    btn.addEventListener('click', () => renderSymptom(btn.getAttribute('data-symptom')));
  });
  renderSymptom('mtp');

  // Granular Sequential Guides
  const guidesData = {
    vivo: [
      { n: '1', t: 'Unlock & Enable Mobile Data', d: 'OriginOS / Funtouch OS checks cellular entitlement before allowing RNDIS. Ensure SIM data is ON.' },
      { n: '2', t: 'Skip "File Transfer" Popup', d: 'Unplug and replug the USB cable. Leave it on Charging only—tapping File Transfer locks Vivo onto MTP + virtual CD-ROM (PID_6012).' },
      { n: '3', t: 'Keep "Connected device" Selected', d: 'In USB Preferences, keep host control on Connected device and select USB tethering under Use USB for.' },
      { n: '4', t: 'Optional Shizuku Fallback', d: 'If Android 16 carrier config still ignores the toggle, enable Shizuku (Wireless Debugging, no root) inside TetherLens for 1-tap RNDIS.' }
    ],
    android: [
      { n: '1', t: 'Disable Conflicting Hotspots', d: 'Turn off Wi-Fi Hotspot / Wi-Fi Direct before enabling USB tethering on ColorOS, One UI, or HyperOS.' },
      { n: '2', t: 'Use Motherboard / Direct USB Port', d: 'Avoid passive unpowered USB hubs during RNDIS/NCM enumeration.' },
      { n: '3', t: 'Verify in TetherLens Diagnose', d: 'Confirm USB_STATE shows rndis=true or ncm=true and rndis0/usb0 has an IP before checking PC settings.' },
      { n: '4', t: 'Pause Phone VPN Temporarily', d: 'Always-on VPN profiles on Android can block tethered downstream forwarding.' }
    ],
    windows: [
      { n: '1', t: 'Confirm Phone Switched Out of MTP', d: 'Windows cannot create an adapter if Device Manager only sees Portable Devices (MTP). Check TetherLens first.' },
      { n: '2', t: 'Run Rule-Based Recovery (.bat)', d: 'Run Win_Fix_And_Enable_USB_Tethering.bat to start PlugPlay, DeviceInstall, DsmSvc, Dhcp and disable USB Selective Suspend.' },
      { n: '3', t: 'Bind UsbNcm on Windows 10', d: 'If Device Manager shows an Unknown CDC NCM device, pick Microsoft -> UsbNcm Host Device manually.' },
      { n: '4', t: 'Check VPN Network Lock', d: 'Temporarily disconnect ExpressVPN / PIA kill-switches or refresh adapters inside multi-WAN tools like HypoMux.' }
    ]
  };

  const guideTabs = document.querySelectorAll('.guide-tab');
  const guidePanel = document.getElementById('guidePanel');

  function renderGuide(key) {
    const items = guidesData[key];
    if (!items || !guidePanel) return;
    guideTabs.forEach((tab) => {
      const active = tab.getAttribute('data-guide') === key;
      tab.className = active
        ? 'guide-tab shrink-0 whitespace-nowrap rounded-full bg-blue-600 px-4 py-2 text-xs font-bold text-white shadow-xs transition'
        : 'guide-tab shrink-0 whitespace-nowrap rounded-full border border-slate-200 bg-white/90 px-4 py-2 text-xs font-bold text-slate-700 transition hover:border-blue-300';
    });

    guidePanel.innerHTML = items.map((item) => `
      <div class="specular-glass-subtle rounded-2xl p-5">
        <div class="flex items-start gap-3">
          <span class="inline-flex h-7 w-7 shrink-0 items-center justify-center rounded-full bg-blue-100 text-xs font-extrabold text-blue-800">${item.n}</span>
          <div>
            <h3 class="text-base font-bold text-slate-900">${item.t}</h3>
            <p class="mt-1.5 text-sm leading-relaxed text-slate-600">${item.d}</p>
          </div>
        </div>
      </div>
    `).join('');
  }

  guideTabs.forEach((tab) => {
    tab.addEventListener('click', () => renderGuide(tab.getAttribute('data-guide')));
  });
  renderGuide('vivo');

  // Copy CLI command
  const copyCmdBtn = document.getElementById('copyCmdBtn');
  const winCmdText = document.getElementById('winCmdText');
  if (copyCmdBtn && winCmdText) {
    copyCmdBtn.addEventListener('click', async () => {
      try {
        await navigator.clipboard.writeText(winCmdText.textContent.trim());
        copyCmdBtn.textContent = 'Copied';
        setTimeout(() => { copyCmdBtn.textContent = 'Copy'; }, 1800);
      } catch {
        copyCmdBtn.textContent = 'Copy manually';
      }
    });
  }
})();
