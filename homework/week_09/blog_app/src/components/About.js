export class About {
  render() {
    return `
      <section class="about" id="about">
        <div class="about-container">
          <div class="about-avatar">
            <div class="avatar-placeholder">姬</div>
          </div>
          <div class="about-content">
            <h2>关于我</h2>
            <p class="about-intro">
              一名热爱技术与创造的学习者，横跨环境工程与软件开发两个领域。
              我相信技术的力量可以解决真实世界的问题——无论是处理氨氮废水，
              还是用代码构建一个实用的网页。
            </p>
            <div class="about-skills">
              <span class="skill-tag">Vue.js</span>
              <span class="skill-tag">JavaScript</span>
              <span class="skill-tag">Unity</span>
              <span class="skill-tag">Blender</span>
              <span class="skill-tag">微信小程序</span>
              <span class="skill-tag">Python</span>
              <span class="skill-tag">环境工程</span>
            </div>
            <p class="about-quote">
              "探索、创造、分享 —— 每一步都值得被记录。"
            </p>
          </div>
        </div>
      </section>
    `;
  }
}
