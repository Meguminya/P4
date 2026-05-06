export class Header {
  render() {
    return `
      <header class="header">
        <nav class="nav">
          <div class="logo">My Blog</div>
          <ul class="nav-links">
            <li><a href="#">首页</a></li>
            <li><a href="#">文章</a></li>
            <li><a href="#">关于</a></li>
            <li><a href="#">联系</a></li>
          </ul>
        </nav>
      </header>
    `;
  }
}