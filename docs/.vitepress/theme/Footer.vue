<template>
  <footer class="VPFooter">
    <div class="layout-footer">
      <div class="link-columns">
        <div class="column">
          <h4>Documentation</h4>
          <a href="/miLauncher/docs/user-guide/">User Guide</a>
          <a href="/miLauncher/docs/developer-guide/">Developer Guide</a>
          <a href="/miLauncher/docs/contributor-guide/">Contributor Guide</a>
          <a href="/miLauncher/reference/index.html" target="_blank" rel="noreferrer">SDK Reference</a>
        </div>
        <div class="column">
          <h4>Get miLauncher</h4>
          <a href="https://github.com/allen-s-projects-D/miLauncher/releases" target="_blank" rel="noreferrer">Stable releases</a>
          <a href="https://github.com/allen-s-projects-D/miLauncher/actions/workflows/build-nightly.yml" target="_blank" rel="noreferrer">Development builds</a>
          <a href="https://github.com/allen-s-projects-D/miLauncher" target="_blank" rel="noreferrer">Source code</a>
        </div>
        <div class="column">
          <h4>Legal</h4>
          <a href="/miLauncher/privacy-policy">Privacy Policy</a>
          <a href="/miLauncher/license">License</a>
        </div>
      </div>
      <p class="copyright">
        miLauncher is a community-maintained fork of Kvaesitso. Copyright notices and upstream
        license terms are retained. Built with VitePress.
      </p>
    </div>
  </footer>
</template>
<style lang="scss">
  .layout-footer {
    border-top: 1px solid var(--vp-c-divider);
    padding: 2rem 2rem 4rem;
    max-width: 1100px;
    margin: 0 auto;
    .link-columns {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
      .column {
        display: flex;
        flex-direction: column;
        row-gap: 0.25rem;
        h4 {
          font-weight: 600;
          margin-bottom: 0.5rem;
        }
        a {
          color: var(--vp-c-text-2);
          text-decoration: none;
          &:hover {
            text-decoration: underline;
            color: var(--vp-c-brand);
          }
        }
      }
      gap: 2rem;
    }
    .copyright {
      margin-top: 2rem;
      font-size: 0.8em;
      color: var(--vp-c-text);
    }
  }
</style>
