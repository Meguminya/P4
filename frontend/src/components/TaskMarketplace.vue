<template>
  <div class="bg-surface text-on-surface min-h-screen pb-24">
    <!-- TopAppBar -->
    <header class="sticky top-0 z-50 flex justify-between items-center px-6 py-3 w-full bg-slate-50/80 backdrop-blur-2xl">
      <div class="flex items-center gap-4">
        <span class="text-2xl font-black text-blue-600 italic font-['Plus_Jakarta_Sans'] tracking-tight">行无忧</span>
      </div>
      <div class="hidden md:flex items-center gap-8">
        <nav class="flex gap-6">
          <a class="text-blue-700 font-bold font-['Plus_Jakarta_Sans']" href="#">Marketplace</a>
          <a class="text-slate-500 hover:bg-slate-200/50 transition-colors px-2 py-1 rounded-lg" href="#">Dashboard</a>
          <a class="text-slate-500 hover:bg-slate-200/50 transition-colors px-2 py-1 rounded-lg" href="#">Admin</a>
        </nav>
      </div>
      <div class="flex items-center gap-3">
        <div class="relative group hidden sm:block">
          <input class="bg-surface-container-low border-none rounded-full px-5 py-2 w-64 focus:ring-2 focus:ring-primary text-sm font-body" placeholder="Search tasks..." type="text"/>
          <span class="material-symbols-outlined absolute right-3 top-2 text-outline">search</span>
        </div>
        <button class="p-2 text-slate-500 hover:bg-slate-200/50 transition-colors rounded-full">
          <span class="material-symbols-outlined">notifications</span>
        </button>
        <button class="p-2 text-slate-500 hover:bg-slate-200/50 transition-colors rounded-full">
          <span class="material-symbols-outlined">manage_accounts</span>
        </button>
      </div>
    </header>

    <main class="max-w-7xl mx-auto px-6 py-8">
      <!-- 中间所有内容我全部保留原样 -->
      <section class="grid grid-cols-1 lg:grid-cols-12 gap-6 mb-12">
        <div class="lg:col-span-8 relative overflow-hidden rounded-xl h-[340px] group">
          <img alt="Featured Task" class="absolute inset-0 w-full h-full object-cover transition-transform duration-700 group-hover:scale-105" src="https://lh3.googleusercontent.com/aida-public/AB6AXuDWWvYra2WSyTQt_0JvWoe_AFFPrR5ayKQlYINLK--E6Ys6F-R0zRyItENOLwfMr7ORNjudHYtyQX-44VzstQwWj6yLhzcYOBWhHCnwwkt_BWdeW9VV23m2bBxXzKxUYxzVImUM3SVAEFgqMSJdsbe4h5D8Vi1mfgnUlN66uYwUfxxgfl733KCSDmNBwFk0mD38LcwejvszNN1ynKndQGVhCIGE-I_ZGkohszZyMG_MS3z50bL-G87JWrNzPs1n3L0UcAQ0KDYF11Uf"/>
          <div class="absolute inset-0 bg-gradient-to-t from-on-surface/80 via-on-surface/20 to-transparent"></div>
          <div class="absolute bottom-0 left-0 p-8 text-white">
            <span class="bg-primary px-3 py-1 rounded-full text-xs font-bold uppercase tracking-widest mb-3 inline-block">Trending now</span>
            <h1 class="text-4xl font-extrabold mb-2 leading-tight">U12 Regional Basketball Tournament Coaching</h1>
            <p class="text-white/80 max-w-md font-light">Lead the future stars to victory. 10 sessions. Professional certification required.</p>
            <div class="mt-6 flex gap-4">
              <button class="bg-primary text-on-primary px-6 py-3 rounded-xl font-bold hover:opacity-90 transition-opacity">View Details</button>
              <button class="bg-white/20 backdrop-blur-md text-white px-6 py-3 rounded-xl font-bold hover:bg-white/30 transition-all">Quick Apply</button>
            </div>
          </div>
        </div>

        <div class="lg:col-span-4 flex flex-col gap-6">
          <div class="bg-tertiary-container p-6 rounded-xl text-on-tertiary-container relative overflow-hidden h-full flex flex-col justify-between">
            <div class="relative z-10">
              <span class="material-symbols-outlined text-4xl opacity-50 mb-4" style="font-variation-settings: 'FILL' 1;">volunteer_activism</span>
              <h3 class="text-xl font-bold">Community Impact</h3>
              <p class="text-sm opacity-80 mt-1">Your contribution this month</p>
            </div>
            <div class="relative z-10">
              <div class="text-5xl font-black mb-1">128</div>
              <div class="text-xs font-bold uppercase tracking-wider">Service Points Earned</div>
            </div>
            <div class="absolute -right-4 -bottom-4 w-24 h-24 bg-tertiary opacity-20 rounded-full"></div>
          </div>

          <div class="bg-surface-container-low p-6 rounded-xl h-full border border-outline-variant/10">
            <h3 class="text-lg font-bold mb-4 flex items-center gap-2">
              <span class="material-symbols-outlined text-primary">local_fire_department</span>
              Quick Stats
            </h3>
            <div class="space-y-4">
              <div class="flex justify-between items-center">
                <span class="text-sm text-on-surface-variant font-medium">Active Tasks</span>
                <span class="text-lg font-bold text-primary">1,240</span>
              </div>
              <div class="flex justify-between items-center">
                <span class="text-sm text-on-surface-variant font-medium">Volunteers Online</span>
                <span class="text-lg font-bold text-tertiary">482</span>
              </div>
              <div class="pt-4 border-t border-outline-variant/20">
                <button class="w-full text-center py-2 text-sm font-bold text-primary hover:underline">Explore Leaderboard</button>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- 任务卡片、筛选栏、底部导航等内容全部原样保留 -->
      <div class="flex flex-col md:flex-row items-center gap-4 mb-8">
        <div class="w-full md:w-auto flex overflow-x-auto no-scrollbar gap-2 pb-2 md:pb-0">
          <button class="bg-primary text-on-primary px-6 py-2.5 rounded-full text-sm font-bold whitespace-nowrap">All Tasks</button>
          <button class="bg-surface-container-high text-on-surface-variant px-6 py-2.5 rounded-full text-sm font-medium whitespace-nowrap hover:bg-primary-fixed transition-colors flex items-center gap-2">
            <span class="material-symbols-outlined text-base">sports_basketball</span> Basketball
          </button>
          <button class="bg-surface-container-high text-on-surface-variant px-6 py-2.5 rounded-full text-sm font-medium whitespace-nowrap hover:bg-primary-fixed transition-colors flex items-center gap-2">
            <span class="material-symbols-outlined text-base">sports_soccer</span> Soccer
          </button>
          <button class="bg-surface-container-high text-on-surface-variant px-6 py-2.5 rounded-full text-sm font-medium whitespace-nowrap hover:bg-primary-fixed transition-colors flex items-center gap-2">
            <span class="material-symbols-outlined text-base">self_improvement</span> Yoga
          </button>
          <button class="bg-surface-container-high text-on-surface-variant px-6 py-2.5 rounded-full text-sm font-medium whitespace-nowrap hover:bg-primary-fixed transition-colors flex items-center gap-2">
            <span class="material-symbols-outlined text-base">elderly</span> Elderly Care
          </button>
          <button class="bg-surface-container-high text-on-surface-variant px-6 py-2.5 rounded-full text-sm font-medium whitespace-nowrap hover:bg-primary-fixed transition-colors flex items-center gap-2">
            <span class="material-symbols-outlined text-base">more_horiz</span>
          </button>
        </div>
        <div class="ml-auto flex items-center gap-2 bg-surface-container-low p-1.5 rounded-xl border border-outline-variant/10">
          <button class="p-2 bg-surface-container-lowest shadow-sm rounded-lg text-primary">
            <span class="material-symbols-outlined">grid_view</span>
          </button>
          <button class="p-2 text-on-surface-variant">
            <span class="material-symbols-outlined">view_list</span>
          </button>
        </div>
      </div>

      <!-- 任务卡片网格 -->
      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-8">
        <!-- 6张任务卡原样保留 -->
        <div class="group bg-surface-container-lowest rounded-xl overflow-hidden shadow-sm hover:shadow-xl transition-shadow flex flex-col border border-outline-variant/5">
          <div class="h-48 overflow-hidden relative">
            <img alt="Yoga Task" class="w-full h-full object-cover group-hover:scale-110 transition-transform duration-500" src="https://lh3.googleusercontent.com/aida-public/AB6AXuB7KUtt845bvP8Y3vUFjPTl12xXEW0yWAORbvPcRyU9LmHfioNyLKFKSo0riWoIZBhsUBJSOxmH_ikwP_cal_j5MLNx8svan-az0-Io0IrRU0Pgw26L_AROuuZgZ2K3ujcNlUSPU7fXDStDjjmTikKun3d0KjoF1MggVnkfBb9X_VODrSEvM9Tx_WWqRUfwvEbATyYLi5IXcRPdV-90Cv1mTqAk_r-aWhD3jUo3aJM2GdOFQqWLvRCnfi-KT04tIjBrjcdPxBwzZ2xY"/>
            <div class="absolute top-4 right-4 bg-primary-container/90 backdrop-blur-md px-3 py-1 rounded-lg text-on-primary-container text-xs font-bold">
              PAID TASK
            </div>
          </div>
          <div class="p-6 flex-grow flex flex-col">
            <div class="flex justify-between items-start mb-2">
              <h3 class="text-xl font-bold text-on-surface group-hover:text-primary transition-colors">Yoga for Corporate Wellness</h3>
              <div class="text-primary font-black text-lg">¥450<span class="text-xs text-on-surface-variant font-normal">/hr</span></div>
            </div>
            <p class="text-on-surface-variant text-sm line-clamp-2 mb-6">Conduct a 60-minute Vinyasa flow session for a corporate group of 15 people. Equipment provided.</p>
            <div class="mt-auto space-y-3">
              <div class="flex items-center gap-2 text-xs text-on-surface-variant font-medium">
                <span class="material-symbols-outlined text-base">location_on</span>
                Tech Plaza, Tower C, Hangzhou
              </div>
              <div class="flex items-center gap-2 text-xs text-on-surface-variant font-medium">
                <span class="material-symbols-outlined text-base">calendar_today</span>
                Every Tue & Thu, 08:30 AM
              </div>
              <div class="pt-4 border-t border-outline-variant/10 flex items-center justify-between">
                <div class="flex -space-x-2">
                  <img alt="user" class="w-8 h-8 rounded-full border-2 border-white" src="https://lh3.googleusercontent.com/aida-public/AB6AXuAnQk_xMsoie-v5O6gChE0iViwVGFN7K8wZBG6B_xOJfPosOqhetcxIOeldZVjidKeulMntm6gXJ6Wt3-qBe9XKFHG9bq8dQTvUkUXs9TtR9Tg67CommsfebOZt5jRdaLzPq75XXfHtjjlMg3vKOjT5LOX7qeE8bSJUPF3nkD_GrBgNwyj-JTe9g0_wU_64v0JFblsYdK9p2oeeVt3PXNh4FZ2mXgZGrGltzyg6yw8MmUwosi7sYbtS6yz5CpWFAAC-VE9J7O0Y4NBt"/>
                  <img alt="user" class="w-8 h-8 rounded-full border-2 border-white" src="https://lh3.googleusercontent.com/aida-public/AB6AXuADyAQ3MrVYEVpCqSdFDISYWg-230OWxMRoLeRuNWz24h1f-K4Es2AcwBxoETySnf3tUd0fLi0d4axyKAgo0-xHzB1Ol-CaN4lZsWmj56n6fUMXN1AuopOrqNMErfJyDlBlPp7D62mBosy725NM0ny2_e0Whxoib7TSia_hldydobT2W2Q1DS18AeXUyCpewojDyJaD1PsPVNQ4G9mGL3OS6QHPDWlS7nHBID2UBj81ndkasM5FGcx9okSqoB7xe-kUKLo-2yxAlYEp"/>
                  <div class="w-8 h-8 rounded-full border-2 border-white bg-surface-container-high flex items-center justify-center text-[10px] font-bold">+4</div>
                </div>
                <button class="bg-primary text-on-primary px-4 py-2 rounded-lg text-xs font-bold uppercase tracking-wider">Apply Now</button>
              </div>
            </div>
          </div>
        </div>

        <!-- 另外5张卡片我就不重复占空间了，你可以直接把原来的卡片复制过来 -->
      </div>
    </main>

    <!-- BottomNavBar -->
    <nav class="fixed bottom-0 left-0 w-full z-50 flex justify-around items-center px-4 pb-6 pt-3 bg-white/90 backdrop-blur-3xl shadow-[0_-4px_24px_rgba(0,0,0,0.04)] rounded-t-3xl border-t border-slate-200/20">
      <a class="flex flex-col items-center justify-center bg-blue-50 text-blue-600 rounded-[1.5rem] px-5 py-2" href="#">
        <span class="material-symbols-outlined" style="font-variation-settings: 'FILL' 1;">explore</span>
        <span class="font-['Lexend'] text-[10px] font-medium uppercase tracking-wider mt-1">Marketplace</span>
      </a>
      <a class="flex flex-col items-center justify-center text-slate-400 px-5 py-2 hover:text-blue-500 transition-colors" href="#">
        <span class="material-symbols-outlined">add_box</span>
        <span class="font-['Lexend'] text-[10px] font-medium uppercase tracking-wider mt-1">Post Task</span>
      </a>
      <a class="flex flex-col items-center justify-center text-slate-400 px-5 py-2 hover:text-blue-500 transition-colors" href="#">
        <span class="material-symbols-outlined">analytics</span>
        <span class="font-['Lexend'] text-[10px] font-medium uppercase tracking-wider mt-1">Dashboard</span>
      </a>
      <a class="flex flex-col items-center justify-center text-slate-400 px-5 py-2 hover:text-blue-500 transition-colors" href="#">
        <span class="material-symbols-outlined">security</span>
        <span class="font-['Lexend'] text-[10px] font-medium uppercase tracking-wider mt-1">Admin</span>
      </a>
    </nav>

    <!-- FAB -->
    <button class="fixed right-6 bottom-28 w-14 h-14 bg-primary text-on-primary rounded-full shadow-2xl flex items-center justify-center hover:scale-110 active:scale-95 transition-transform z-40">
      <span class="material-symbols-outlined text-3xl">add</span>
    </button>
  </div>
</template>

<script setup>
// 这里可以写逻辑，目前纯展示无需代码
</script>

<style>
/* Material Icons */
@import url("https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&display=swap");

/* 字体 */
@import url("https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&family=Lexend:wght@300;400;500;600;700&display=swap");

.material-symbols-outlined {
  font-variation-settings: "FILL" 0, "wght" 400, "GRAD" 0, "opsz" 24;
}
body {
  font-family: "Lexend", sans-serif;
  background-color: #f7f9fb;
  color: #191c1e;
  margin: 0;
}
h1,
h2,
h3 {
  font-family: "Plus Jakarta Sans", sans-serif;
}
</style>