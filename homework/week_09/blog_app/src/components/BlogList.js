// ============================================================
// 文件：src/components/BlogList.js（完整版·含存储和筛选）
// 用途：文章列表渲染 + LocalStorage 管理 + 筛选功能
//
// 核心流程：
//   1. constructor: 从 LocalStorage 加载数据（首次用默认数据）
//   2. render: 渲染筛选栏 + 文章卡片 + 新增表单
//   3. bindEvents: 绑定筛选按钮、搜索框、新增/删除按钮事件
// ============================================================

import { posts as defaultPosts } from '../data/posts.js';
import { storage } from '../data/storage.js';

export class BlogList {
  constructor() {
    // === 状态变量 ===
    this.filter = '全部';                // 当前分类筛选（默认显示全部）
    this.searchQuery = '';               // 搜索关键词
    this.showAddForm = false;            // 是否显示新增文章表单
    this.editId = null;                  // 正在编辑的文章 ID（null = 新增模式）

    // === 数据初始化 ===
    // 优先从 LocalStorage 读取；没有则使用默认的 8 篇文章
    this.posts = storage.getPosts(defaultPosts);
  }

  // ========== 渲染方法 ==========

  render() {
    const filtered = this.getFilteredPosts();
    return `
      <section class="blog-list" id="blog-list">
        <h2>我的项目</h2>

        ${this.renderFilters()}

        ${this.renderAddButton()}
        ${this.showAddForm ? this.renderPostForm() : ''}

        <div class="result-count">共 ${filtered.length} 个项目</div>

        ${filtered.length > 0
          ? `<div class="posts-grid">
              ${filtered.map(post => this.renderPostCard(post)).join('')}
            </div>`
          : '<p class="empty-message">😕 没有找到相关文章</p>'
        }
      </section>
    `;
  }

  /** 渲染筛选栏：分类按钮 + 搜索框 */
  renderFilters() {
    const categories = ['全部', 'Web开发', '小程序', '游戏开发', '3D建模', '科研项目'];
    return `
      <div class="filters">
        <div class="filter-buttons">
          ${categories.map(cat => `
            <button
              class="filter-btn ${this.filter === cat ? 'active' : ''}"
              data-category="${cat}"
            >${cat}</button>
          `).join('')}
        </div>
        <input
          type="text"
          class="search-input"
          placeholder="🔍 搜索项目标题..."
          value="${this.searchQuery}"
        />
      </div>
    `;
  }

  /** 渲染新增/编辑文章表单 */
  renderPostForm() {
    const isEditing = this.editId !== null;
    const post = isEditing
      ? this.posts.find(p => p.id === this.editId)
      : { title: '', excerpt: '', category: 'JavaScript' };

    return `
      <div class="post-form">
        <h3>${isEditing ? '编辑项目' : '新增项目'}</h3>
        <input type="text" class="form-title" placeholder="项目标题" value="${post.title}" />
        <textarea class="form-excerpt" placeholder="项目简介">${post.excerpt}</textarea>
        <select class="form-category">
          <option value="Web开发" ${post.category === 'Web开发' ? 'selected' : ''}>Web开发</option>
          <option value="小程序" ${post.category === '小程序' ? 'selected' : ''}>小程序</option>
          <option value="游戏开发" ${post.category === '游戏开发' ? 'selected' : ''}>游戏开发</option>
          <option value="3D建模" ${post.category === '3D建模' ? 'selected' : ''}>3D建模</option>
          <option value="科研项目" ${post.category === '科研项目' ? 'selected' : ''}>科研项目</option>
        </select>
        <div class="form-actions">
          <button class="btn-submit">${isEditing ? '保存修改' : '发布项目'}</button>
          <button class="btn-cancel">取消</button>
        </div>
      </div>
    `;
  }

  /** 渲染新增文章按钮 */
  renderAddButton() {
    return `
      <div class="add-post-area">
        <button class="btn-add-post">
          ${this.showAddForm ? '收起表单 ▲' : '+ 新增项目'}
        </button>
      </div>
    `;
  }

  /** 渲染单篇文章卡片（带删除和编辑按钮） */
  renderPostCard(post) {
    return `
      <article class="post-card">
        <span class="category">${post.category}</span>
        <h3>${post.title}</h3>
        <p>${post.excerpt}</p>
        <div class="meta">
          <span>${post.date}</span>
          <span>${post.readTime}</span>
        </div>
        <div class="post-actions">
          <button class="btn-edit" data-id="${post.id}">编辑</button>
          <button class="btn-delete" data-id="${post.id}">删除</button>
        </div>
      </article>
    `;
  }

  // ========== 筛选方法 ==========

  /** 根据当前筛选条件和搜索词过滤文章 */
  getFilteredPosts() {
    let filtered = this.posts;

    // 按分类筛选
    if (this.filter !== '全部') {
      filtered = filtered.filter(post => post.category === this.filter);
    }

    // 按标题搜索（忽略首尾空格，不区分大小写）
    if (this.searchQuery.trim()) {
      const query = this.searchQuery.trim().toLowerCase();
      filtered = filtered.filter(post =>
        post.title.toLowerCase().includes(query)
      );
    }

    return filtered;
  }

  // ========== 事件绑定方法 ==========

  /** 绑定所有 UI 交互事件 */
  bindEvents() {
    this.bindFilterEvents();
    this.bindAddPostEvents();
    this.bindFormEvents();
    this.bindPostActionEvents();
  }

  /** 绑定筛选按钮和搜索框事件 */
  bindFilterEvents() {
    // 分类筛选按钮点击
    document.querySelectorAll('.filter-btn').forEach(btn => {
      btn.addEventListener('click', (e) => {
        this.filter = e.target.dataset.category;
        this.renderAndBind();
        // 筛选后平滑滚动到文章列表区域
        document.querySelector('.blog-list')?.scrollIntoView({ behavior: 'smooth' });
      });
    });

    // 搜索框输入
    const searchInput = document.querySelector('.search-input');
    searchInput?.addEventListener('input', (e) => {
      this.searchQuery = e.target.value;
      this.renderAndBind();
    });
  }

  /** 绑定新增文章按钮事件 */
  bindAddPostEvents() {
    const addBtn = document.querySelector('.btn-add-post');
    addBtn?.addEventListener('click', () => {
      this.showAddForm = !this.showAddForm;
      this.editId = null; // 关闭表单时重置编辑状态
      this.renderAndBind();
    });
  }

  /** 绑定新增/编辑表单提交和取消事件 */
  bindFormEvents() {
    const submitBtn = document.querySelector('.btn-submit');
    const cancelBtn = document.querySelector('.btn-cancel');

    submitBtn?.addEventListener('click', () => {
      const title = document.querySelector('.form-title')?.value.trim();
      const excerpt = document.querySelector('.form-excerpt')?.value.trim();
      const category = document.querySelector('.form-category')?.value;

      // 表单验证：标题和摘要不能为空
      if (!title) {
        alert('请输入文章标题');
        return;
      }
      if (!excerpt) {
        alert('请输入文章摘要');
        return;
      }

      if (this.editId !== null) {
        // 编辑模式：更新已有文章
        this.posts = storage.updatePost(this.posts, this.editId, {
          title, excerpt, category,
          date: new Date().toISOString().split('T')[0], // 更新日期为今天
          readTime: '5分钟' // 简单估算
        });
      } else {
        // 新增模式：添加新文章
        this.posts = storage.addPost(this.posts, {
          title, excerpt, category,
          date: new Date().toISOString().split('T')[0],
          readTime: '5分钟'
        });
      }

      // 重置表单状态
      this.showAddForm = false;
      this.editId = null;
      this.renderAndBind();
    });

    cancelBtn?.addEventListener('click', () => {
      this.showAddForm = false;
      this.editId = null;
      this.renderAndBind();
    });
  }

  /** 绑定文章卡片上的编辑和删除按钮事件 */
  bindPostActionEvents() {
    // 删除按钮
    document.querySelectorAll('.btn-delete').forEach(btn => {
      btn.addEventListener('click', (e) => {
        const id = Number(e.target.dataset.id);
        if (confirm('确定要删除这篇文章吗？此操作不可恢复。')) {
          this.posts = storage.deletePost(this.posts, id);
          this.renderAndBind();
        }
      });
    });

    // 编辑按钮
    document.querySelectorAll('.btn-edit').forEach(btn => {
      btn.addEventListener('click', (e) => {
        const id = Number(e.target.dataset.id);
        this.editId = id;
        this.showAddForm = true;
        this.renderAndBind();
        // 编辑模式下滚动到表单
        document.querySelector('.post-form')?.scrollIntoView({ behavior: 'smooth' });
      });
    });
  }

  /** 重新渲染并重新绑定所有事件 */
  renderAndBind() {
    const blogListEl = document.querySelector('.blog-list');
    if (blogListEl) {
      // 只替换 blog-list 区域的内容，避免影响其他组件
      blogListEl.outerHTML = this.render();
      this.bindEvents();
    }
  }
}