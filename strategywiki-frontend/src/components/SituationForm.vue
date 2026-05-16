<script setup lang="ts">
import { reactive } from 'vue'
import { Promotion, Refresh } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import type { SituationAnalyzeRequest } from '@/api/types'
import { ref } from 'vue'

const props = defineProps<{
  loading: boolean
}>()

const emit = defineEmits<{
  submit: [payload: SituationAnalyzeRequest]
}>()

const formRef = ref<FormInstance>()
const form = reactive<SituationAnalyzeRequest>({
  game: '文明6',
  civilization: '德国',
  goal: '科技胜利',
  turn: 45,
  cityCount: 4,
  terrains: ['山脉', '丘陵'],
  neighbor: '阿兹特克',
  neighborThreat: '高',
  description: '我不知道接下来该补兵还是铺学院',
})

const rules: FormRules = {
  game: [{ required: true, message: '请选择游戏', trigger: 'change' }],
  civilization: [{ required: true, message: '请输入文明 / 国家', trigger: 'blur' }],
  goal: [{ required: true, message: '请选择目标路线', trigger: 'change' }],
  terrains: [{ required: true, type: 'array', min: 1, message: '至少选择一个地形', trigger: 'change' }],
}

const terrainOptions = ['山脉', '丘陵', '河流', '平原', '森林', '海岸']
const goals = ['科技胜利', '文化胜利', '征服胜利']
const threats = ['低', '中', '高']

async function submit() {
  if (!formRef.value || props.loading) {
    return
  }
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  emit('submit', { ...form, terrains: [...form.terrains] })
}

function resetDemo() {
  Object.assign(form, {
    game: '文明6',
    civilization: '德国',
    goal: '科技胜利',
    turn: 45,
    cityCount: 4,
    terrains: ['山脉', '丘陵'],
    neighbor: '阿兹特克',
    neighborThreat: '高',
    description: '我不知道接下来该补兵还是铺学院',
  })
}
</script>

<template>
  <section class="form-panel">
    <div class="tool-header">
      <div>
        <p class="eyebrow">Imperial Almanac</p>
        <h1>呈报疆域情报</h1>
      </div>
      <el-tooltip content="恢复演示局势" placement="bottom">
        <el-button :icon="Refresh" circle aria-label="恢复演示局势" @click="resetDemo" />
      </el-tooltip>
    </div>

    <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="situation-form">
      <div class="form-grid">
        <el-form-item label="游戏" prop="game">
          <el-select v-model="form.game" aria-label="游戏">
            <el-option label="文明6" value="文明6" />
          </el-select>
        </el-form-item>
        <el-form-item label="文明 / 国家" prop="civilization">
          <el-input v-model="form.civilization" maxlength="64" />
        </el-form-item>
        <el-form-item label="目标路线" prop="goal">
          <el-select v-model="form.goal" aria-label="目标路线">
            <el-option v-for="goal in goals" :key="goal" :label="goal" :value="goal" />
          </el-select>
        </el-form-item>
        <el-form-item label="邻居威胁" prop="neighborThreat">
          <el-segmented v-model="form.neighborThreat" :options="threats" />
        </el-form-item>
        <el-form-item label="当前回合" prop="turn">
          <el-input-number v-model="form.turn" :min="1" :max="1000" controls-position="right" />
        </el-form-item>
        <el-form-item label="城市数量" prop="cityCount">
          <el-input-number v-model="form.cityCount" :min="1" :max="200" controls-position="right" />
        </el-form-item>
        <el-form-item label="邻居对象" prop="neighbor">
          <el-input v-model="form.neighbor" maxlength="64" />
        </el-form-item>
      </div>

      <el-form-item label="地形特征" prop="terrains">
        <el-checkbox-group v-model="form.terrains" class="terrain-options">
          <el-checkbox-button v-for="terrain in terrainOptions" :key="terrain" :label="terrain" :value="terrain" />
        </el-checkbox-group>
      </el-form-item>

      <el-form-item label="补充描述" prop="description">
        <el-input
          v-model="form.description"
          type="textarea"
          :rows="4"
          maxlength="1000"
          show-word-limit
          resize="none"
        />
      </el-form-item>

      <el-button type="primary" size="large" :icon="Promotion" :loading="loading" @click="submit">
        开启局势推演
      </el-button>
    </el-form>
  </section>
</template>
