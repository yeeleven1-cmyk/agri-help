<script setup>
defineProps({page:Number,total:Number});defineEmits(["change"]);
</script>
<template><div class="pagination"><button :disabled="page<=1" @click="$emit('change',-1)">上一页</button><span>第 {{page}} / {{Math.max(1,Math.ceil(total/9))}} 页 · 共 {{total}} 条</span><button :disabled="page*9>=total" @click="$emit('change',1)">下一页</button></div></template>