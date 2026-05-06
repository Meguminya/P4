// ============================================================
// 文件：src/main.js（最终版）
// 用途：应用主入口，组合所有组件并启动渲染
// 变更：BlogList 改为完整版，增加内部事件绑定调用
// ============================================================

import './styles/main.css';
import { Header } from './components/Header.js';
import { Hero } from './components/Hero.js';
import { BlogList } from './components/BlogList.js';
import { Footer } from './components/Footer.js';

class App {
  constructor() {
    this.header = new Header();
    this.hero = new Hero();
    this.blogList = new BlogList();  // 已是完整版，自带状态和事件
    this.footer = new Footer();
  }

  render() {
    const app = document.getElementById('app');
    app.innerHTML = `
      ${this.header.render()}
      <main>
        ${this.hero.render()}
        ${this.blogList.render()}
      </main>
      ${this.footer.render()}
    `;

    this.bindEvents();
    // BlogList 有自己独立的事件绑定方法，渲染后调用
    this.blogList.bindEvents();
  }

  bindEvents() {
    const ctaBtn = document.querySelector('.cta-button');
    ctaBtn?.addEventListener('click', () => {
      document.querySelector('.blog-list')?.scrollIntoView({
        behavior: 'smooth'
      });
    });
  }
}

new App().render();