import './styles/main.css';
import { Header } from './components/Header.js';
import { Hero } from './components/Hero.js';
import { BlogList } from './components/BlogList.js';
import { Footer } from './components/Footer.js';

class App {
  constructor() {
    this.header = new Header();
    this.hero = new Hero();
    this.blogList = new BlogList();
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
  }

  bindEvents() {
    // 绑定CTA按钮点击事件
    const ctaBtn = document.querySelector('.cta-button');
    ctaBtn?.addEventListener('click', () => {
      document.querySelector('.blog-list').scrollIntoView({
        behavior: 'smooth'
      });
    });
  }
}

new App().render();