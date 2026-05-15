<template>
  <div class="app-shell">
    <header class="topbar">
      <RouterLink class="brand" to="/" aria-label="StrategyWiki Copilot 首页">
        <span class="brand-mark">SW</span>
        <span>
          <strong>StrategyWiki Copilot</strong>
          <small>策略游戏知识库与局势分析助手</small>
        </span>
      </RouterLink>

      <nav class="nav-links" aria-label="主导航">
        <RouterLink to="/">首页</RouterLink>
        <RouterLink to="/chat">智能问答</RouterLink>
        <RouterLink to="/situation">局势分析</RouterLink>
      </nav>
    </header>

    <main>
      <RouterView />
    </main>
  </div>
</template>
