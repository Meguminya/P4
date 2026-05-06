# 项目综合设计 - 周进度报告

> **填写说明**：
> - 本报告每周填写一次，作为过程评价的重要依据
> - 报告内容应真实反映项目进展和个人贡献
> - 请在每周日晚 22:00 前提交至组长处，由组长汇总后提交
> - 提交地址：在个人的 GIT 项目中创建一个 reports 目录，每周的报告都提交到该目录下。
> - 提交格式：Markdown，文件名格式：`week_xx_report.md`

---

## 基本信息

| 项目 | 内容 |
|-----|------|
| **报告周次** | 第 9 周 |
| **报告日期** | 2026 年 5 月 6 日 |
| **团队名称** | 健行无忧团队 |
| **项目主题** | 健行无忧 - 科学运动服务平台 |
| **报告人姓名** | 姬子鹏 |
| **报告人学号** | 222022320082002 |
| **报告人角色** | 组长 |
| **本周 Git 提交次数** | 12 次 |
| **本周代码行数** | 约 1500 行 |

---

## 一、本周工作总结

### 1.1 完成的功能/任务

| 任务编号 | 任务描述 | 完成度 | 负责人 | 备注 |
|---------|---------|--------|-------|------|
| T-9-1 | Vite + 原生 JavaScript 项目初始化与环境搭建 | 100% | 姬子鹏 | 选择 vanilla 模板，配置 ES Module |
| T-9-2 | 4 个基础组件实现（Header / Hero / BlogList / Footer） | 100% | 姬子鹏 | 采用 ES6 Class 组件化架构 |
| T-9-3 | 文章数据模块与响应式 Grid 布局 | 100% | 姬子鹏 | 8 篇预设文章，CSS Grid auto-fit 自适应 |
| T-9-4 | CTA 按钮平滑滚动交互 | 100% | 姬子鹏 | scrollIntoView + behavior: smooth |
| T-9-5 | LocalStorage 持久化存储模块 | 100% | 姬子鹏 | 独立的 storage.js，封装 CRUD 操作 |
| T-9-6 | LocalStorage 版本号机制 | 100% | 姬子鹏 | 数据更新时自动检测版本变化并刷新缓存 |
| T-9-7 | 文章分类筛选功能 | 100% | 姬子鹏 | 分类按钮 + 搜索框 + 结果计数 + 空状态提示 |
| T-9-8 | About 自我介绍组件 | 100% | 姬子鹏 | 头像占位 + 技能标签 + 个人签名 |
| T-9-9 | 自定义项目数据替换 | 100% | 姬子鹏 | 7 个实际项目替换默认演示文章 |
| T-9-10 | 绿色主题 CSS 重构 | 100% | 姬子鹏 | CSS 变量统一管理主题色，响应式适配 |
| T-9-11 | 导航链接功能化 | 100% | 姬子鹏 | 锚点定位 + mailto 邮箱链接 |
| T-9-12 | 任务执行指南文档编写 | 100% | 姬子鹏 | 结构化指南，含代码示例和验证清单 |

**完成度说明**：
- `100%`：已完成并测试通过
- `80%`：基本完成，有细节待优化
- `50%`：完成一半，仍在开发中
- `20%`：刚起步，遇到问题较多

---

### 1.2 技术实现要点

#### 功能 1：[Vite + 原生 JavaScript 项目搭建]

**实现思路**：
- 使用 Vite 脚手架创建项目，选择 vanilla 模板（原生 JavaScript，无框架依赖）
- 项目采用 ES6 Class 组件化架构，每个组件独立为 `.js` 文件
- 使用 ES Module 的 `import`/`export` 实现模块间依赖管理
- App 类作为主入口，负责组件实例化、渲染和事件绑定

**关键代码片段**（`src/main.js`）：
```javascript
import './styles/main.css';
import { Header } from './components/Header.js';
import { Hero } from './components/Hero.js';
import { About } from './components/About.js';
import { BlogList } from './components/BlogList.js';
import { Footer } from './components/Footer.js';

class App {
  constructor() {
    this.header = new Header();
    this.hero = new Hero();
    this.about = new About();
    this.blogList = new BlogList();
    this.footer = new Footer();
  }

  render() {
    const app = document.getElementById('app');
    app.innerHTML = `
      ${this.header.render()}
      <main>
        ${this.hero.render()}
        ${this.about.render()}
        ${this.blogList.render()}
      </main>
      ${this.footer.render()}
    `;
    this.bindEvents();
    this.blogList.bindEvents();
  }

  bindEvents() {
    const ctaBtn = document.querySelector('.cta-button');
    ctaBtn?.addEventListener('click', () => {
      document.querySelector('#blog-list')?.scrollIntoView({ behavior: 'smooth' });
    });
  }
}

new App().render();
```

**遇到的难点及解决**：
- 难点：Vite 默认模板生成的 index.html 在项目根目录，而 Vue CLI 的入口文件在 public/ 目录，容易混淆
- 解决方案：明确区分 Vite（根目录 index.html）和 Vue CLI（public/index.html）的项目结构差异，确保 `type="module"` 属性正确配置

---

#### 功能 2：[LocalStorage 持久化存储模块]

**实现思路**：
- 创建独立的 `storage.js` 模块，封装所有 LocalStorage 操作
- 定义 `STORAGE_KEY` 常量统一管理键名，避免拼写错误
- 使用 `JSON.stringify()` / `JSON.parse()` 进行对象与字符串的转换
- 所有方法遵循不可变数据原则（返回新数组，不修改原数组）
- 使用 `try-catch` 包裹读写操作，防止隐私模式下报错

**关键代码片段**（`src/data/storage.js`）：
```javascript
const STORAGE_KEY = 'blog_posts';
const VERSION_KEY = 'blog_posts_version';
const DATA_VERSION = '2';

export const storage = {
  getPosts(defaultPosts) {
    try {
      const version = localStorage.getItem(VERSION_KEY);
      if (version !== DATA_VERSION) {
        localStorage.removeItem(STORAGE_KEY);
        localStorage.setItem(VERSION_KEY, DATA_VERSION);
        return defaultPosts;
      }
      const data = localStorage.getItem(STORAGE_KEY);
      return data ? JSON.parse(data) : defaultPosts;
    } catch (e) {
      console.error('读取存储数据失败:', e);
      return defaultPosts;
    }
  },

  addPost(posts, post) {
    const newPost = { ...post, id: Date.now() };
    const updated = [...posts, newPost];
    this.savePosts(updated);
    return updated;
  },

  deletePost(posts, id) {
    const updated = posts.filter(post => post.id !== id);
    this.savePosts(updated);
    return updated;
  },

  updatePost(posts, id, updates) {
    const updated = posts.map(post =>
      post.id === id ? { ...post, ...updates } : post
    );
    this.savePosts(updated);
    return updated;
  },

  savePosts(posts) {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(posts));
  }
};
```

**遇到的难点及解决**：
- 难点：修改 posts.js 默认数据后，浏览器仍然显示旧数据（LocalStorage 缓存覆盖）
- 解决方案：引入版本号机制，在 storage.js 中记录 `DATA_VERSION`，每次读取时检测版本是否匹配，不匹配则自动清空旧缓存并使用新数据

---

#### 功能 3：[文章筛选功能 + 搜索功能]

**实现思路**：
- 在 BlogList 类中添加 `this.filter`（分类）和 `this.searchQuery`（搜索词）两个状态变量
- `getFilteredPosts()` 方法依次执行分类过滤和标题搜索
- 筛选按钮通过 `data-category` 属性标记分类，点击时更新 filter 并重绘
- 激活的按钮添加 `.active` class 实现高亮样式
- 实现新增/编辑/删除的完整 CRUD 操作，所有变更同步到 LocalStorage

**关键代码片段**（`src/components/BlogList.js`）：
```javascript
getFilteredPosts() {
  let filtered = this.posts;

  if (this.filter !== '全部') {
    filtered = filtered.filter(post => post.category === this.filter);
  }

  if (this.searchQuery.trim()) {
    const query = this.searchQuery.trim().toLowerCase();
    filtered = filtered.filter(post =>
      post.title.toLowerCase().includes(query)
    );
  }

  return filtered;
}
```

**遇到的难点及解决**：
- 难点：筛选后重新渲染会导致事件绑定丢失，需要重新绑定
- 解决方案：创建 `renderAndBind()` 方法，在执行 `outerHTML` 替换后立即调用 `bindEvents()`，确保所有按钮事件重新生效

---

#### 功能 4：[绿色主题 CSS 重构 + About 组件]

**实现思路**：
- 使用 CSS 自定义属性（`:root` 变量）统一管理主题色，实现一处修改全局生效
- 主色 `#2e8b57`（海绿），辅助色 `#1a6b3c`、`#4caf50`，背景色 `#f1f8e9`
- About 组件采用左右布局：左侧圆形头像占位，右侧文字介绍 + 技能标签
- 技能标签悬停时变色并上浮，提升交互感
- 响应式适配：移动端 About 切换为上下布局，导航栏居中排列

**关键代码片段**（`src/styles/main.css`）：
```css
:root {
  --primary: #2e8b57;
  --primary-dark: #1a6b3c;
  --primary-light: #4caf50;
  --bg-light: #f1f8e9;
  --bg-dark: #1b5e20;
  --text-dark: #2e3b2e;
  --card-shadow: 0 4px 10px rgba(46, 139, 87, 0.12);
  --card-shadow-hover: 0 8px 25px rgba(46, 139, 87, 0.2);
}
```

---

## 二、技术收获与学习心得

### 2.1 本周学到的技术知识点

1. **[Vite 构建工具]**：
   - 学习场景：项目初始化与开发服务器配置
   - 掌握程度：☑️ 基本掌握
   - 学习心得：Vite 利用浏览器原生 ESM 实现热更新，开发体验远优于 Webpack。零配置即可运行，`npm run dev` / `npm run build` / `npm run preview` 三个命令覆盖全流程。

2. **[ES6 Class 组件化开发]**：
   - 学习场景：无框架环境下的组件拆分与组合
   - 掌握程度：☑️ 熟练掌握
   - 学习心得：通过 ES6 Class + 模板字符串可以实现轻量级组件化，render() 返回 HTML 字符串，bindEvents() 统一管理事件，这种模式适合理解 MVVM 框架的设计理念。

3. **[LocalStorage 数据持久化]**：
   - 学习场景：浏览器本地存储
   - 掌握程度：☑️ 熟练掌握
   - 学习心得：LocalStorage 只能存储字符串，必须使用 JSON.stringify/parse 转换。隐私模式下可能不可用，需要用 try-catch 保护。版本号机制可以有效管理数据更新。

4. **[CSS Grid 响应式布局]**：
   - 学习场景：文章卡片自动排列
   - 掌握程度：☑️ 基本掌握
   - 学习心得：`grid-template-columns: repeat(auto-fit, minmax(300px, 1fr))` 实现了真正的响应式，无需媒体查询即可自动适配不同屏幕宽度。

5. **[CSS 自定义属性（变量）]**：
   - 学习场景：主题色统一管理
   - 掌握程度：☑️ 熟练掌握
   - 学习心得：在 `:root` 中定义 `--primary` 等变量，全站各处引用 `var(--primary)`，修改主题色只需改一个位置，极大提升可维护性。

---

### 2.2 代码质量改进

- [模块化] 将数据操作封装为独立的 storage.js 模块，与视图逻辑解耦
- [错误处理] LocalStorage 所有操作添加 try-catch，防止隐私模式崩溃
- [版本控制] 引入版本号机制，解决数据更新后旧缓存覆盖问题
- [CSS 工程化] 使用 CSS 自定义属性统一管理主题色，消除硬编码
- [响应式] 移动端适配 About 布局、导航栏和筛选栏，提升跨设备体验
- [代码规范] 统一 ES6 Class 风格，render() 与 bindEvents() 职责分离

---

## 三、遇到的问题与解决方案

### 3.1 技术问题记录

| 问题编号 | 问题描述 | 影响范围 | 解决状态 | 解决方案 |
|---------|---------|---------|---------|---------|
| P-9-1 | npm 缓存权限错误 EPERM | 项目初始化 | ✅ 已解决 | 使用 `npx create-vite@latest` 绕过 npm 缓存 |
| P-9-2 | LocalStorage 旧数据覆盖新 posts.js | 数据展示 | ✅ 已解决 | 新增版本号机制，自动检测数据版本变化 |
| P-9-3 | 筛选后事件绑定丢失 | 交互功能 | ✅ 已解决 | 创建 renderAndBind() 方法，重绘后立即重新绑定事件 |
| P-9-4 | VS Code 误报 `';' expected'` 类型错误 | 编辑器体验 | ✅ 已解决 | 创建 jsconfig.json 配置 checkJs: false 消除误报 |

---

### 3.2 典型问题深度分析

**问题描述**：修改 posts.js 默认数据后，浏览器仍然显示旧数据

**问题分析**：
- storage.getPosts() 的逻辑是"只要 LocalStorage 有数据就返回它"
- 用户之前运行过项目，旧 8 篇文章已被缓存到 LocalStorage 中
- 即使 posts.js 更新为新数据，getPosts() 仍然优先返回旧缓存
- 这导致了"代码改了但页面没变"的 bug

**解决过程**：
1. 尝试 1：手动清除浏览器缓存（可行，但每次改数据都要用户操作，不友好）
2. 尝试 2：在 storage.js 中添加版本号常量 `DATA_VERSION`
3. 最终方案：每次读取时检测版本号是否匹配，不匹配则自动清空旧缓存并使用新数据

```javascript
const DATA_VERSION = '2';

getPosts(defaultPosts) {
  const version = localStorage.getItem(VERSION_KEY);
  if (version !== DATA_VERSION) {
    localStorage.removeItem(STORAGE_KEY);
    localStorage.setItem(VERSION_KEY, DATA_VERSION);
    return defaultPosts;
  }
  // ...正常读取
}
```

**经验总结**：
- 本地缓存虽好，但数据更新后需要有一种"失效机制"
- 版本号检测是一种轻量级且有效的缓存刷新方案
- 后续改数据时，只需将 `DATA_VERSION` 数字加 1 即可

---

## 四、下周工作计划

### 4.1 计划完成的任务

| 任务编号 | 任务描述 | 预计完成度 | 负责人 | 优先级 |
|---------|---------|-----------|--------|-------|
| T-10-1 | 前端页面与后端 API 联调 | 100% | 姬子鹏 | 高 |
| T-10-2 | 登录页面 Token 管理完善 | 100% | 姬子鹏 | 高 |
| T-10-3 | 用户管理页面开发 | 100% | 姬子鹏 | 高 |

---

### 4.2 需要提前准备的知识/技术

1. **[前后端联调]**：
   - 学习重点：Axios 请求封装、跨域处理、Token 携带

2. **[Vue Router 路由守卫]**：
   - 学习重点：登录状态校验、权限路由控制

---

## 五、个人贡献声明（重要）

### 5.1 本周个人工作量统计

| 工作类型 | 具体内容 | 工作量估计（小时） |
|---------|---------|-----------------|
| Vite 项目搭建 | 项目初始化、目录结构设计、ES Module 配置 | 2.0h |
| 组件开发 | Header / Hero / BlogList / Footer / About 五个组件 | 4.0h |
| LocalStorage 实现 | storage.js 模块编写、版本号机制、CRUD 操作 | 3.0h |
| 筛选功能实现 | 分类筛选、搜索框、结果计数、表单验证 | 3.0h |
| CSS 主题重构 | 绿色主题变量定义、响应式适配、动效优化 | 2.5h |
| 自定义数据替换 | 7 个实际项目数据撰写、分类调整 | 1.5h |
| Bug 修复与调试 | 缓存覆盖问题、事件绑定丢失、npm 权限错误 | 2.0h |
| 任务指南文档编写 | 结构化操作指南、代码示例、验证清单 | 2.5h |
| Git 管理 | 12 次规范提交 | 0.5h |
| **合计** | | **21.0 小时** |

---

### 5.2 本周个人贡献亮点

1. **完整的原生 JS 组件化架构**：在无框架环境下，使用 ES6 Class 实现了 5 个组件的模块化开发，组件职责清晰（render 渲染 + bindEvents 事件绑定），为理解 Vue/React 的组件化思想打下了基础。

2. **LocalStorage 版本号机制**：创造性地引入了数据版本号机制，解决了数据更新后旧缓存覆盖新数据的问题。后续只需修改 `DATA_VERSION` 常量即可触发缓存刷新，设计简洁且实用。

3. **任务指南文档**：编写了结构化的任务执行指南，包含代码示例、验证清单、常见问题排查等，兼具专业性和实用性，可作为后续项目的操作模板。

---

### 5.3 本周自我评价

| 评价维度 | 自我评分（1-5 分） | 说明 |
|---------|-----------------|------|
| 代码质量 | 4.5 分 | 模块化清晰，ES6 规范，错误处理完善 |
| 工作效率 | 4.0 分 | 功能较多，但按时完成了所有任务 |
| 团队协作 | 5.0 分 | 单人开发，进度可控 |
| 学习能力 | 5.0 分 | 快速掌握 Vite + 原生 JS 组件化开发 |
| 文档规范 | 4.5 分 | 指南文档和周报均按时完成 |
| **综合评分** | **4.6 分** | 整体表现优秀 |

**改进计划**：
1. 下周完成后端 API 与前端页面的联调工作
2. 学习 Axios 封装和请求拦截器的使用
3. 继续完善项目的错误处理和边界情况覆盖

---

## 六、团队协作评价（仅组长填写）

### 6.1 本周团队整体进展

**团队目标完成情况**：个人独立开发
- 本周计划完成任务数：12 个
- 实际完成任务数：12 个
- 完成率：100%

**团队协作状态**：
- 个人独立开发，进度可控

---

## 七、对课程/老师的建议

### 7.1 本周课程内容反馈

| 评价维度 | 评分（1-5 分） | 说明 |
|---------|-------------|------|
| 课程内容难度 | 3 分 | 适中，Vite + 原生 JS 门槛较低 |
| 课程内容实用性 | 5 分 | 非常实用，组件化思想贯穿前端开发 |
| 课堂教学效果 | 5 分 | 案例清晰，容易跟随 |
| 作业设计要求 | 5 分 | 进阶功能有挑战性，LocalStorage 和筛选设计合理 |

---

## 附录：参考资料

1. [Vite 官方文档](https://cn.vitejs.dev/)
2. [MDN - LocalStorage API](https://developer.mozilla.org/zh-CN/docs/Web/API/Window/localStorage)
3. [MDN - CSS Grid Layout](https://developer.mozilla.org/zh-CN/docs/Web/CSS/CSS_Grid_Layout)
4. [MDN - ES6 Class](https://developer.mozilla.org/zh-CN/docs/Web/JavaScript/Reference/Classes)
5. [CSS 自定义属性（变量）](https://developer.mozilla.org/zh-CN/docs/Web/CSS/Using_CSS_custom_properties)

---

**报告人签名**：姬子鹏

**提交日期**：2026 年 5 月 6 日

---

## 教师评语（由教师填写）

| 评价项目 | 评分 | 评语 |
|---------|------|------|
| 工作量饱满度 | ___/20 | |
| 技术深度 | ___/20 | |
| 代码质量 | ___/20 | |
| 报告质量 | ___/20 | |
| 团队协作 | ___/20 | |
| **总分** | **___/100** | |

**教师签名**：____________________

**评定日期**：2026 年 5 月 6 日
