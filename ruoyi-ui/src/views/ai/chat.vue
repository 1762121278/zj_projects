<template>
  <div class="ai-chat-wrapper">

    <!-- ===== 左侧会话列表 ===== -->
    <div class="sidebar">
      <div class="sidebar-header">
        <el-button
          class="btn-new-chat"
          :loading="creatingConv"
          :disabled="isStreaming"
          @click="handleNewConversation"
        >
          <i v-if="!creatingConv" class="el-icon-edit-outline"></i>
          新对话
        </el-button>
      </div>

      <div class="conv-list" v-loading="loadingConvs" element-loading-text="加载中...">
        <div v-if="!loadingConvs && conversations.length === 0" class="conv-empty">
          暂无对话记录
        </div>
        <div
          v-for="conv in conversations"
          :key="conv.id"
          class="conv-item"
          :class="{ active: currentConvId === conv.id }"
          @click="handleSelectConversation(conv.id)"
        >
          <span class="conv-title">{{ conv.title }}</span>
          <div class="conv-actions" @click.stop>
            <el-tooltip content="重命名" placement="top" :enterable="false">
              <el-button
                type="text"
                class="conv-action-btn"
                icon="el-icon-edit"
                @click="openRenameDialog(conv)"
              ></el-button>
            </el-tooltip>
            <el-tooltip content="删除" placement="top" :enterable="false">
              <el-button
                type="text"
                class="conv-action-btn conv-action-btn--danger"
                icon="el-icon-delete"
                @click="handleDeleteConversation(conv.id)"
              ></el-button>
            </el-tooltip>
          </div>
        </div>
      </div>
    </div>

    <!-- ===== 主聊天区域 ===== -->
    <div class="chat-main">

      <!-- 欢迎屏（无会话选中时显示） -->
      <div v-if="!currentConvId" class="welcome-screen">
        <div class="welcome-avatar">✦</div>
        <div class="welcome-title">你好，我是 AI 助手</div>
        <div class="welcome-subtitle">点击左上角「新对话」开始聊天</div>
      </div>

      <!-- 消息列表 -->
      <div v-show="currentConvId" class="messages-area" ref="messagesArea">
        <div v-if="loadingMessages" class="messages-loading">
          <i class="el-icon-loading"></i> 加载消息中...
        </div>

        <template v-else>
          <div
            v-for="(msg, index) in messages"
            :key="index"
            class="msg-row"
            :class="msg.role"
          >
            <!-- AI 头像 -->
            <div v-if="msg.role === 'assistant'" class="avatar ai-av">✦</div>

            <!-- 气泡内容 -->
            <div class="bubble" :class="msg.role + '-bubble'">
              <!-- AI 消息：渲染 Markdown -->
              <template v-if="msg.role === 'assistant'">
                <div v-if="msg.loading" class="loading-dots">
                  <span></span><span></span><span></span>
                </div>
                <div
                  v-else
                  class="markdown-body"
                  :class="{ 'typing-cursor': msg.streaming }"
                  v-html="renderMarkdown(msg.content)"
                ></div>
              </template>
              <!-- 用户消息：纯文本 -->
              <template v-else>
                <span class="user-text">{{ msg.content }}</span>
              </template>
            </div>

            <!-- 用户头像 -->
            <div v-if="msg.role === 'user'" class="avatar user-av">我</div>
          </div>
        </template>
      </div>

      <!-- 输入区域 -->
      <div v-show="currentConvId" class="input-area">
        <div class="input-box" :class="{ focused: inputFocused }">
          <el-input
            v-model="inputText"
            type="textarea"
            :autosize="{ minRows: 1, maxRows: 5 }"
            placeholder="输入消息，Enter 发送，Shift+Enter 换行"
            resize="none"
            :disabled="isStreaming"
            @keydown.enter.native="handleEnterKey"
            @focus="inputFocused = true"
            @blur="inputFocused = false"
          ></el-input>
          <el-button
            class="btn-send"
            :disabled="isStreaming || !inputText.trim()"
            @click="handleSendMessage"
          >
            <svg viewBox="0 0 24 24" width="16" height="16" fill="white">
              <path d="M2 21l21-9L2 3v7l15 2-15 2z"/>
            </svg>
          </el-button>
        </div>
        <div class="input-hint">AI 生成内容仅供参考，请注意甄别</div>
      </div>
    </div>

    <!-- ===== 重命名对话框 ===== -->
    <el-dialog
      title="重命名会话"
      :visible.sync="renameDialogVisible"
      width="380px"
      :close-on-click-modal="false"
      @opened="$refs.renameInput && $refs.renameInput.focus()"
    >
      <el-input
        ref="renameInput"
        v-model="renameTitle"
        maxlength="50"
        show-word-limit
        placeholder="请输入新名称"
        @keyup.enter.native="submitRename"
      ></el-input>
      <span slot="footer" class="dialog-footer">
        <el-button @click="renameDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitRename" :disabled="!renameTitle.trim()">确 认</el-button>
      </span>
    </el-dialog>

  </div>
</template>

<script>
import { getToken } from '@/utils/auth'
import { listConversations, createConversation, renameConversation, deleteConversation, listMessages } from '@/api/ai/chat'

export default {
  name: 'AiChat',
  data() {
    return {
      // 会话列表
      conversations: [],
      loadingConvs: false,
      creatingConv: false,
      // 当前会话
      currentConvId: null,
      // 消息列表
      messages: [],
      loadingMessages: false,
      // 输入
      inputText: '',
      inputFocused: false,
      // SSE 流式状态
      isStreaming: false,
      currentReader: null,   // fetch ReadableStream reader
      // 重命名弹窗
      renameDialogVisible: false,
      renameTitle: '',
      renameTargetId: null
    }
  },
  mounted() {
    this.loadConversations(true)
  },
  beforeDestroy() {
    this.abortStream()
  },
  methods: {

    // ================================================================
    // 会话管理
    // ================================================================

    async loadConversations(autoSelect = false) {
      this.loadingConvs = true
      try {
        const res = await listConversations()
        if (res.code === 200) {
          this.conversations = res.data || []
          // 自动选中第一个会话
          if (autoSelect && this.conversations.length > 0 && !this.currentConvId) {
            this.selectConversation(this.conversations[0].id)
          }
        }
      } catch (e) {
        this.$message.error('加载会话列表失败')
      } finally {
        this.loadingConvs = false
      }
    },

    async handleNewConversation() {
      if (this.isStreaming) return
      this.creatingConv = true
      try {
        const res = await createConversation()
        if (res.code === 200) {
          this.currentConvId = res.data.id
          this.messages = []
          await this.loadConversations()
          this.$nextTick(() => this.focusInput())
        } else {
          this.$message.error('新建失败：' + (res.msg || res.code))
        }
      } catch (e) {
        this.$message.error('新建失败，请重试')
      } finally {
        this.creatingConv = false
      }
    },

    async handleSelectConversation(id) {
      if (this.isStreaming || id === this.currentConvId) return
      this.currentConvId = id
      await this.loadMessages(id)
    },

    async selectConversation(id) {
      this.currentConvId = id
      await this.loadMessages(id)
    },

    async loadMessages(conversationId) {
      this.loadingMessages = true
      this.messages = []
      try {
        const res = await listMessages(conversationId)
        if (res.code === 200) {
          this.messages = (res.data || []).map(m => ({
            role: m.role,
            content: m.content,
            loading: false,
            streaming: false
          }))
          this.$nextTick(() => {
            this.scrollToBottom()
            this.focusInput()
          })
        }
      } catch (e) {
        this.$message.error('加载消息失败')
      } finally {
        this.loadingMessages = false
      }
    },

    openRenameDialog(conv) {
      this.renameTargetId = conv.id
      this.renameTitle = conv.title
      this.renameDialogVisible = true
    },

    async submitRename() {
      const title = this.renameTitle.trim()
      if (!title) return
      try {
        const res = await renameConversation(this.renameTargetId, title)
        if (res.code === 200) {
          this.renameDialogVisible = false
          await this.loadConversations()
          this.$message.success('重命名成功')
        } else {
          this.$message.error('重命名失败：' + (res.msg || res.code))
        }
      } catch (e) {
        this.$message.error('重命名失败，请重试')
      }
    },

    handleDeleteConversation(id) {
      this.$confirm('确认删除该对话及所有消息？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const res = await deleteConversation(id)
          if (res.code === 200) {
            if (this.currentConvId === id) {
              this.currentConvId = null
              this.messages = []
            }
            await this.loadConversations()
            this.$message.success('删除成功')
          } else {
            this.$message.error('删除失败：' + (res.msg || res.code))
          }
        } catch (e) {
          this.$message.error('删除失败，请重试')
        }
      }).catch(() => {})
    },

    // ================================================================
    // 发送消息 —— Fetch SSE（支持自定义请求头，携带 JWT Token）
    // ================================================================

    handleEnterKey(e) {
      // Shift+Enter 换行，单独 Enter 发送
      if (!e.shiftKey) {
        e.preventDefault()
        this.handleSendMessage()
      }
    },

    async handleSendMessage() {
      if (this.isStreaming || !this.currentConvId) return
      const text = this.inputText.trim()
      if (!text) return

      this.inputText = ''
      this.isStreaming = true

      // 追加用户消息
      this.messages.push({ role: 'user', content: text, loading: false, streaming: false })

      // 追加 AI loading 占位
      const aiMsgIndex = this.messages.length
      this.messages.push({ role: 'assistant', content: '', loading: true, streaming: false })
      this.$nextTick(() => this.scrollToBottom())

      // 构建 SSE URL
      const baseUrl = process.env.VUE_APP_BASE_API || ''
      const url = `${baseUrl}/ai/chat/stream?conversationId=${this.currentConvId}&message=${encodeURIComponent(text)}`
      const token = getToken()

      try {
        const response = await fetch(url, {
          method: 'GET',
          headers: {
            Authorization: 'Bearer ' + token
          }
        })

        if (!response.ok) {
          throw new Error(`HTTP ${response.status}`)
        }

        const reader = response.body.getReader()
        this.currentReader = reader
        const decoder = new TextDecoder('utf-8')
        let buffer = ''
        let firstChunk = true

        // 更新 AI 气泡状态：从 loading → streaming
        this.$set(this.messages, aiMsgIndex, {
          ...this.messages[aiMsgIndex],
          loading: false,
          streaming: true
        })

        while (true) {
          const { done, value } = await reader.read()
          if (done) break

          buffer += decoder.decode(value, { stream: true })
          const lines = buffer.split('\n')
          buffer = lines.pop() // 最后一行可能不完整，保留到下轮

          for (const line of lines) {
            const trimmed = line.trim()
            if (!trimmed) continue

            // SSE 格式：`event: xxx` 或 `data: xxx`
            if (trimmed.startsWith('event:')) {
              this._sseEvent = trimmed.slice(6).trim()
            } else if (trimmed.startsWith('data:')) {
              const data = trimmed.slice(5).trim()
              const event = this._sseEvent || 'message'
              this._sseEvent = null

              if (event === 'message') {
                const msg = this.messages[aiMsgIndex]
                this.$set(this.messages, aiMsgIndex, {
                  ...msg,
                  content: msg.content + data,
                  loading: false,
                  streaming: true
                })
                this.$nextTick(() => this.scrollToBottom())

              } else if (event === 'done') {
                // 流式结束
                this.$set(this.messages, aiMsgIndex, {
                  ...this.messages[aiMsgIndex],
                  streaming: false
                })
                this.isStreaming = false
                this.currentReader = null
                // 刷新会话列表（自动命名后更新标题）
                this.loadConversations()
                return

              } else if (event === 'error') {
                throw new Error(data || 'AI 服务异常')
              }
            }
          }
        }
      } catch (e) {
        if (e.name === 'AbortError') return // 主动取消，不报错
        const errMsg = e.message || '服务异常，请重试'
        this.$set(this.messages, aiMsgIndex, {
          role: 'assistant',
          content: '',
          loading: false,
          streaming: false,
          error: errMsg
        })
        this.$message.error('AI 响应失败：' + errMsg)
      } finally {
        this.isStreaming = false
        this.currentReader = null
        this.$nextTick(() => this.focusInput())
      }
    },

    abortStream() {
      if (this.currentReader) {
        try { this.currentReader.cancel() } catch (_) {}
        this.currentReader = null
      }
      this.isStreaming = false
    },

    // ================================================================
    // Markdown 渲染（轻量版，支持代码块/行内代码/粗体/列表/换行）
    // ================================================================

    renderMarkdown(text) {
      if (!text) return ''
      let html = this.escapeHtml(text)

      // 代码块 ```lang\n...\n```
      html = html.replace(
        /```[\w]*\n?([\s\S]*?)```/g,
        '<pre class="code-block"><code>$1</code></pre>'
      )
      // 行内代码 `...`
      html = html.replace(/`([^`\n]+)`/g, '<code class="inline-code">$1</code>')
      // 加粗 **...**
      html = html.replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
      // 斜体 *...*（不匹配 **)
      html = html.replace(/(?<!\*)\*(?!\*)(.+?)(?<!\*)\*(?!\*)/g, '<em>$1</em>')
      // 无序列表
      html = html.replace(/^[-*] (.+)$/gm, '<li>$1</li>')
      html = html.replace(/(<li>[\s\S]*?<\/li>)/g, '<ul>$1</ul>')
      // 有序列表
      html = html.replace(/^\d+\. (.+)$/gm, '<li>$1</li>')
      // 换行
      html = html.replace(/\n/g, '<br>')

      return html
    },

    escapeHtml(str) {
      return String(str)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
    },

    // ================================================================
    // 辅助
    // ================================================================

    scrollToBottom() {
      const el = this.$refs.messagesArea
      if (el) el.scrollTop = el.scrollHeight
    },

    focusInput() {
      // 聚焦到 el-input 内部的 textarea
      const el = this.$el.querySelector('.input-area textarea')
      if (el) el.focus()
    }
  }
}
</script>

<style scoped>
/* ===== 整体布局 ===== */
.ai-chat-wrapper {
  display: flex;
  height: calc(100vh - 84px); /* 减去 RuoYi 顶部导航栏高度 */
  background: #f5f6fa;
  overflow: hidden;
  font-family: -apple-system, BlinkMacSystemFont, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif;
}

/* ===== 左侧会话栏 ===== */
.sidebar {
  width: 220px;
  min-width: 220px;
  background: #fff;
  border-right: 1px solid #ebeef5;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.sidebar-header {
  padding: 12px 12px 8px;
  border-bottom: 1px solid #f0f0f0;
}

.btn-new-chat {
  width: 100% !important;
  background: #f0f4ff !important;
  border: 1px dashed #409eff !important;
  color: #409eff !important;
  border-radius: 8px !important;
  font-size: 13px !important;
  transition: background 0.2s !important;
}
.btn-new-chat:hover {
  background: #d9eaff !important;
}

.conv-list {
  flex: 1;
  overflow-y: auto;
  padding: 6px 8px;
}

.conv-empty {
  text-align: center;
  color: #aaa;
  font-size: 13px;
  padding: 24px 0;
}

/* 会话条目 */
.conv-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 10px;
  border-radius: 8px;
  cursor: pointer;
  font-size: 13px;
  color: #333;
  transition: background 0.15s;
  user-select: none;
  gap: 4px;
}
.conv-item:hover {
  background: #f5f7fa;
}
.conv-item.active {
  background: #ecf5ff;
  color: #409eff;
  font-weight: 500;
}

.conv-title {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  min-width: 0;
}

.conv-actions {
  display: none;
  align-items: center;
  flex-shrink: 0;
}
.conv-item:hover .conv-actions,
.conv-item.active .conv-actions {
  display: flex;
}

.conv-action-btn {
  padding: 2px 4px !important;
  color: #909399 !important;
  font-size: 13px !important;
}
.conv-action-btn:hover {
  color: #409eff !important;
}
.conv-action-btn--danger:hover {
  color: #f56c6c !important;
}

/* ===== 主聊天区 ===== */
.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  min-width: 0;
  background: #f5f6fa;
}

/* 欢迎页 */
.welcome-screen {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 14px;
  color: #303133;
}
.welcome-avatar {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: linear-gradient(135deg, #6c3be4, #4f6ef7);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: #fff;
  box-shadow: 0 4px 20px rgba(79, 110, 247, 0.3);
}
.welcome-title {
  font-size: 26px;
  font-weight: 600;
  color: #1a1a2e;
}
.welcome-subtitle {
  font-size: 14px;
  color: #909399;
}

/* ===== 消息列表 ===== */
.messages-area {
  flex: 1;
  overflow-y: auto;
  padding: 20px 0 12px;
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.messages-loading {
  text-align: center;
  color: #909399;
  font-size: 13px;
  padding: 40px 0;
}

/* 消息行 */
.msg-row {
  display: flex;
  align-items: flex-start;
  padding: 6px 40px;
  gap: 12px;
  max-width: 900px;
  width: 100%;
  margin: 0 auto;
  box-sizing: border-box;
}
.msg-row.user {
  justify-content: flex-end;
}

/* 头像 */
.avatar {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: bold;
}
.user-av {
  background: #409eff;
  color: #fff;
  font-size: 12px;
}
.ai-av {
  background: linear-gradient(135deg, #6c3be4, #4f6ef7);
  color: #fff;
}

/* 气泡 */
.bubble {
  max-width: 72%;
  padding: 11px 15px;
  border-radius: 14px;
  font-size: 14px;
  line-height: 1.75;
  word-break: break-word;
}
.user-bubble {
  background: #409eff;
  color: #fff;
  border-bottom-right-radius: 4px;
}
.assistant-bubble {
  background: #fff;
  color: #303133;
  border-bottom-left-radius: 4px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.07);
}

/* 打字光标动画 */
.typing-cursor::after {
  content: '|';
  animation: blink 0.7s step-start infinite;
  margin-left: 1px;
  color: #409eff;
}
@keyframes blink {
  50% { opacity: 0; }
}

/* 三点加载动画 */
.loading-dots {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 0;
}
.loading-dots span {
  display: inline-block;
  width: 7px;
  height: 7px;
  background: #c0c4cc;
  border-radius: 50%;
  animation: dotBounce 1.2s infinite;
}
.loading-dots span:nth-child(2) { animation-delay: 0.2s; }
.loading-dots span:nth-child(3) { animation-delay: 0.4s; }
@keyframes dotBounce {
  0%, 60%, 100% { transform: translateY(0); }
  30% { transform: translateY(-6px); }
}

/* Markdown 内容样式 */
.markdown-body >>> pre.code-block {
  background: #1e1e2e;
  color: #cdd6f4;
  padding: 12px 16px;
  border-radius: 8px;
  overflow-x: auto;
  font-size: 13px;
  margin: 8px 0;
  font-family: 'Fira Code', 'Courier New', monospace;
  line-height: 1.6;
}
.markdown-body >>> code.inline-code {
  background: #f0f2f5;
  color: #e83e8c;
  padding: 1px 6px;
  border-radius: 4px;
  font-size: 13px;
  font-family: 'Fira Code', 'Courier New', monospace;
}
.markdown-body >>> ul {
  margin: 6px 0;
  padding-left: 20px;
}
.markdown-body >>> li {
  margin: 3px 0;
}
.markdown-body >>> strong {
  font-weight: 600;
  color: #1a1a2e;
}

/* 错误状态 */
.bubble[data-error] {
  color: #f56c6c;
}

/* ===== 输入区域 ===== */
.input-area {
  padding: 10px 40px 14px;
  background: #f5f6fa;
  flex-shrink: 0;
}

.input-box {
  max-width: 820px;
  margin: 0 auto;
  background: #fff;
  border: 1.5px solid #dcdfe6;
  border-radius: 14px;
  padding: 8px 10px 8px 16px;
  display: flex;
  align-items: flex-end;
  gap: 10px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  transition: border-color 0.2s;
  box-sizing: border-box;
}
.input-box.focused {
  border-color: #409eff;
}

/* 覆盖 el-input 样式 */
.input-box >>> .el-textarea__inner {
  border: none !important;
  padding: 4px 0 !important;
  box-shadow: none !important;
  background: transparent !important;
  font-size: 14px !important;
  line-height: 1.6 !important;
  resize: none !important;
  color: #303133 !important;
  font-family: inherit !important;
}
.input-box >>> .el-textarea__inner::placeholder {
  color: #c0c4cc;
}

.btn-send {
  width: 36px !important;
  height: 36px !important;
  min-width: 36px !important;
  border-radius: 50% !important;
  background: #409eff !important;
  border-color: #409eff !important;
  padding: 0 !important;
  display: flex !important;
  align-items: center !important;
  justify-content: center !important;
  flex-shrink: 0 !important;
  transition: background 0.2s, transform 0.1s !important;
  margin-bottom: 1px;
}
.btn-send:hover:not(:disabled) {
  background: #66b1ff !important;
}
.btn-send:active:not(:disabled) {
  transform: scale(0.92) !important;
}
.btn-send:disabled {
  background: #c0c4cc !important;
  border-color: #c0c4cc !important;
  cursor: not-allowed !important;
}

.input-hint {
  max-width: 820px;
  margin: 5px auto 0;
  font-size: 11px;
  color: #c0c4cc;
  text-align: center;
}

/* 滚动条 */
.conv-list::-webkit-scrollbar,
.messages-area::-webkit-scrollbar {
  width: 4px;
}
.conv-list::-webkit-scrollbar-track,
.messages-area::-webkit-scrollbar-track {
  background: transparent;
}
.conv-list::-webkit-scrollbar-thumb,
.messages-area::-webkit-scrollbar-thumb {
  background: #dcdfe6;
  border-radius: 4px;
}
</style>
