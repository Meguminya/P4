// ============================================================
// 文件：src/data/storage.js
// 用途：封装所有 LocalStorage 操作，提供统一的存取接口
// 设计思想：
//   - STORAGE_KEY 常量统一管理键名，避免拼写错误
//   - 所有方法返回新数组，遵循不可变数据原则
//   - try-catch 保护防止隐私模式/localStorage 不可用时崩溃
//   - addPost/deletePost/updatePost 既操作数据又自动保存
// ============================================================

const STORAGE_KEY = 'blog_posts';
const VERSION_KEY = 'blog_posts_version';
const DATA_VERSION = '2';

export const storage = {

  /**
   * 获取文章数据
   * @param {Array} defaultPosts - 当 LocalStorage 无数据时使用的默认值
   * @returns {Array} 文章数组
   */
  getPosts(defaultPosts) {
    try {
      const version = localStorage.getItem(VERSION_KEY);
      // 版本不匹配说明数据已更新，清空旧数据重新用默认值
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

  /**
   * 保存文章数据到 LocalStorage
   * @param {Array} posts - 要保存的文章数组
   */
  savePosts(posts) {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(posts));
    } catch (e) {
      console.error('保存数据失败:', e);
    }
  },

  /**
   * 添加新文章
   * @param {Array} posts - 当前文章数组
   * @param {Object} post - 新文章数据（不含 id）
   * @returns {Array} 更新后的文章数组
   */
  addPost(posts, post) {
    // 使用 Date.now() 时间戳作为唯一 ID，避免删除后 ID 重复
    const newPost = { ...post, id: Date.now() };
    // 创建新数组（不可变），push 不会修改原数组
    const updated = [...posts, newPost];
    this.savePosts(updated);
    return updated;
  },

  /**
   * 删除文章
   * @param {Array} posts - 当前文章数组
   * @param {number} id - 要删除的文章 ID
   * @returns {Array} 更新后的文章数组
   */
  deletePost(posts, id) {
    const updated = posts.filter(post => post.id !== id);
    this.savePosts(updated);
    return updated;
  },

  /**
   * 更新文章
   * @param {Array} posts - 当前文章数组
   * @param {number} id - 要更新的文章 ID
   * @param {Object} updates - 需要更新的字段（只传要改的字段即可）
   * @returns {Array} 更新后的文章数组
   */
  updatePost(posts, id, updates) {
    const updated = posts.map(post =>
      post.id === id ? { ...post, ...updates } : post
    );
    this.savePosts(updated);
    return updated;
  }

};