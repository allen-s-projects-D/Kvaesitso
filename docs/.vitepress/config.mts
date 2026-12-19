import { defineConfig } from 'vitepress'
import { UserGuideSidebar } from '../docs/user-guide/sidebar.ts'
import { DeveloperGuideSidebar } from '../docs/developer-guide/sidebar.ts'
import { ContributorGuideSidebar } from '../docs/contributor-guide/sidebar.ts'

export default defineConfig({
  title: 'miLauncher',
  description: 'An independent, search-focused, free and open-source launcher for Android',
  base: '/miLauncher/',
  themeConfig: {
    logo: '/miLauncher-mark.svg',
    nav: [
      { text: 'Download', link: '/docs/user-guide/downloads' },
      { text: 'User Guide', link: '/docs/user-guide/' },
      { text: 'Developer Guide', link: '/docs/developer-guide/' },
      { text: 'Contributor Guide', link: '/docs/contributor-guide/' },
    ],
    sidebar: {
      '/docs/user-guide/': UserGuideSidebar,
      '/docs/developer-guide/': DeveloperGuideSidebar,
      '/docs/contributor-guide/': ContributorGuideSidebar,
    },
    socialLinks: [
      { icon: 'github', link: 'https://github.com/allen-s-projects-D/miLauncher' },
    ],
    search: {
      provider: 'local',
    },
    editLink: {
      pattern: 'https://github.com/allen-s-projects-D/miLauncher/edit/main/docs/:path',
    },
  },
  head: [['link', { rel: 'icon', href: '/miLauncher/miLauncher-mark.svg' }]],
})
