export class Header {
  render() {
    return `
      <header class="header" id="top">
        <nav class="nav">
          <div class="logo">姬のBlog</div>
          <ul class="nav-links">
            <li><a href="#" class="nav-home">首页</a></li>
            <li><a href="#blog-list" class="nav-articles">文章</a></li>
            <li><a href="#about" class="nav-about">关于</a></li>
            <li><a href="mailto:jiyanspace@example.com" class="nav-contact">联系</a></li>
          </ul>
        </nav>
      </header>
    `;
  }
}
