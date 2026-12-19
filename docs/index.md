---
layout: home

hero:
  name: 'miLauncher'
  text: 'Search-first. Personal by design.'
  tagline: An independent, open-source launcher for Android. Find what you need, shape your home screen, and choose how connected your launcher should be.
  image:
    src: /miLauncher-mark.svg
    alt: miLauncher logo
  actions:
    - theme: brand
      text: Get miLauncher
      link: /docs/user-guide/downloads
    - theme: alt
      text: Explore the user guide
      link: /docs/user-guide/
    - theme: alt
      text: View source
      link: https://github.com/allen-s-projects-D/miLauncher

features:
  - title: Search-centered
    details: Find installed apps, shortcuts, and results from the providers you enable in one launcher search experience.
  - title: Make it yours
    details: Personalize the home screen with widgets, colors, themed icons, tags, and per-item appearance settings.
  - title: Privacy controls
    details: Keep local data on-device where possible, manage Android permissions, and choose which online providers and plugins can receive requests.
  - title: Extend with plugins
    details: Add providers for weather, files, places, contacts, and calendar data through the plugin system.
---

<script setup>
  import Footer from './.vitepress/theme/Footer.vue'
</script>

<div class="home-screenshots" aria-label="miLauncher screenshots">
  <img src="/img/screenshot-1.png" alt="miLauncher home screen">
  <img src="/img/screenshot-2.png" alt="miLauncher search">
  <img src="/img/screenshot-3.png" alt="miLauncher widgets">
  <img src="/img/screenshot-4.png" alt="miLauncher customization">
  <img src="/img/screenshot-5.png" alt="miLauncher appearance">
  <img src="/img/screenshot-6.png" alt="miLauncher search results">
  <div class="credits">Wallpaper by Allec Gomes on <a href="https://unsplash.com/de/fotos/ein-grunes-blatt-das-auf-einem-gewasser-schwimmt-UcWUMqIsld8" target="_blank" rel="noreferrer">Unsplash.com</a></div>
</div>

## Get started

miLauncher supports Android 8.0 (API 26) and newer. Start with the [installation guide](/docs/user-guide/downloads), then explore the [user guide](/docs/user-guide/) for search, customization, widgets, integrations, and privacy controls.

## Independent project, open source

miLauncher is maintained as its own Android application, with a miLauncher-owned package namespace, brand, plugin SDK, and release process. Its initial implementation was derived from the open-source Kvaesitso codebase. We preserve upstream authorship, copyright notices, and applicable license terms; miLauncher is not affiliated with or endorsed by the upstream maintainers. Read the [project source](https://github.com/allen-s-projects-D/miLauncher), [developer guide](/docs/developer-guide/), and [contributor guide](/docs/contributor-guide/) to learn more.

<Footer></Footer>
