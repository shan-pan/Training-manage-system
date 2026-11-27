<template>
  <div class="login-entry">
    <section class="login-hero">
      <div class="login-hero-inner">
        <div class="login-brand">
          <div class="login-brand-mark">训</div>
          <div class="login-brand-copy">
            <strong>企业内部培训管理系统</strong>
            <span>{{ hero.brandSub }}</span>
          </div>
        </div>

        <h1>{{ hero.title1 }}<br />{{ hero.title2 }}</h1>
        <p class="login-hero-desc">{{ hero.desc }}</p>

        <ul class="login-feature-list">
          <li v-for="feature in hero.features" :key="feature.title">
            <el-icon :size="18"><component :is="feature.icon" /></el-icon>
            <div>
              <strong>{{ feature.title }}</strong>
              <span>{{ feature.desc }}</span>
            </div>
          </li>
        </ul>

        <div class="login-hero-foot">{{ hero.foot }}</div>
      </div>
    </section>

    <section class="login-panel">
      <StudentLoginPanel
        v-if="role === 'student'"
        @switch-role="switchRole('admin')"
      />
      <AdminLoginPanel
        v-else
        @switch-role="switchRole('student')"
      />
    </section>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  ChatDotRound,
  Coin,
  DataLine,
  OfficeBuilding,
  Reading,
  ShoppingCart
} from '@element-plus/icons-vue'
import StudentLoginPanel from '@/components/login/StudentLoginPanel.vue'
import AdminLoginPanel from '@/components/login/AdminLoginPanel.vue'

const route = useRoute()
const router = useRouter()

const role = ref(route.path.startsWith('/admin') ? 'admin' : 'student')

watch(
  () => route.path,
  (path) => {
    role.value = path.startsWith('/admin') ? 'admin' : 'student'
  }
)

const studentHero = {
  brandSub: 'Student Center',
  title1: '好课程，随时学',
  title2: '让成长看得见',
  desc: '学员中心 · 课程商城 / 积分兑换 / 我的课程 / 订单与个人中心',
  foot: '数据来源：课程与学习数据',
  features: [
    { icon: Reading, title: '精选课程', desc: '按分类浏览企业实战课程' },
    { icon: ShoppingCart, title: '购物车与积分', desc: '1 元 = 10 积分，结算即扣积分' },
    { icon: Coin, title: '每日签到', desc: '签到 +10 积分，学习更有动力' },
    { icon: ChatDotRound, title: '学习记录', desc: '我的课程、订单与班级课程' }
  ]
}

const adminHero = {
  brandSub: 'Admin Console',
  title1: '把课程、班级与学习数据',
  title2: '放在一个工作台里',
  desc: '管理端 · 课程 / 班级 / 学生 / 订单 / 内容运营',
  foot: '数据来源：教学与运营数据',
  features: [
    { icon: Reading, title: '课程与章节', desc: '课程信息、封面、章节视频统一维护' },
    { icon: OfficeBuilding, title: '班级与学生', desc: '班级成员、班级课程一键分配' },
    { icon: DataLine, title: '学习数据', desc: '学习时长、积分、打卡记录一眼掌握' },
    { icon: ChatDotRound, title: '内容运营', desc: '资讯、评论、话题与评价管理' }
  ]
}

const hero = computed(() => (role.value === 'admin' ? adminHero : studentHero))

function switchRole(next) {
  router.push(next === 'admin' ? '/admin/login' : '/login')
}
</script>

<style>
.login-entry {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 1.08fr 0.92fr;
  background: #f4f6f9;
}

.login-hero {
  position: relative;
  overflow: hidden;
  background:
    radial-gradient(900px 500px at 12% 8%, rgba(59, 130, 246, 0.3), transparent 60%),
    radial-gradient(700px 420px at 88% 92%, rgba(124, 58, 237, 0.22), transparent 62%),
    linear-gradient(135deg, #0b1526 0%, #101f37 52%, #0d1a2f 100%);
  color: #e2e8f0;
  display: flex;
  align-items: center;
  padding: 56px clamp(32px, 6vw, 88px);
}

.login-hero::before,
.login-hero::after {
  content: '';
  position: absolute;
  border-radius: 50%;
  border: 1px solid rgba(148, 197, 255, 0.14);
}

.login-hero::before {
  width: 420px;
  height: 420px;
  right: -140px;
  top: -120px;
}

.login-hero::after {
  width: 260px;
  height: 260px;
  left: -90px;
  bottom: -110px;
}

.login-hero-inner {
  position: relative;
  z-index: 1;
  max-width: 560px;
}

.login-brand {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 44px;
}

.login-brand-mark {
  width: 42px;
  height: 42px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 18px;
  color: #fff;
  background: linear-gradient(135deg, #2563eb, #60a5fa);
  box-shadow: 0 12px 28px -12px rgba(37, 99, 235, 0.95);
}

.login-brand-copy {
  display: flex;
  flex-direction: column;
  line-height: 1.3;
}

.login-brand-copy strong {
  font-size: 15px;
  letter-spacing: 0.5px;
}

.login-brand-copy span {
  font-size: 11px;
  color: #7f93ad;
  letter-spacing: 1.6px;
  text-transform: uppercase;
}

.login-hero h1 {
  margin: 0 0 16px;
  font-size: clamp(28px, 3.2vw, 40px);
  line-height: 1.35;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.login-hero-desc {
  margin: 0 0 32px;
  color: #94a3b8;
  font-size: 13px;
  line-height: 1.7;
}

.login-feature-list {
  list-style: none;
  margin: 0;
  padding: 0;
  display: grid;
  gap: 16px;
}

.login-feature-list li {
  display: flex;
  align-items: flex-start;
  gap: 12px;
}

.login-feature-list .el-icon {
  margin-top: 2px;
  color: #60a5fa;
}

.login-feature-list div {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.login-feature-list strong {
  font-size: 13px;
  font-weight: 500;
  color: #e2e8f0;
}

.login-feature-list span {
  font-size: 12px;
  color: #7f93ad;
}

.login-hero-foot {
  margin-top: 48px;
  font-size: 11px;
  color: #64748b;
  letter-spacing: 0.5px;
}

.login-panel {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 24px;
}

.login-card {
  width: 100%;
  max-width: 400px;
  background: #fff;
  border: 1px solid var(--border-soft);
  border-radius: 16px;
  box-shadow: 0 24px 60px -32px rgba(15, 23, 42, 0.35);
  padding: 34px 32px 28px;
}

.login-card-head {
  margin-bottom: 22px;
}

.login-card-head h2 {
  margin: 0 0 6px;
  font-size: 22px;
  font-weight: 600;
  color: #1f2d3d;
}

.login-card-head p {
  margin: 0;
  color: #94a3b8;
  font-size: 13px;
}

.login-form-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: -4px 0 18px;
}

.login-muted {
  color: #94a3b8;
  font-size: 12px;
}

.login-submit {
  width: 100%;
  height: 44px;
  font-size: 15px;
  border-radius: 8px;
}

.login-switch {
  margin-top: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-size: 12px;
  color: #94a3b8;
}

.login-switch-link {
  padding: 0;
  border: none;
  background: none;
  color: #2563eb;
  font: inherit;
  cursor: pointer;
}

.login-switch-link:hover {
  text-decoration: underline;
}

@media (max-width: 900px) {
  .login-entry {
    grid-template-columns: 1fr;
  }

  .login-hero {
    display: none;
  }

  .login-panel {
    min-height: 100vh;
  }
}
</style>
