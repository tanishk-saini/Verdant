/**
 * Internal Messaging & Price Negotiation Module
 */

const Messages = {
  conversations: [],
  activeConversation: null,
  activeMessages: [],
  pollInterval: null,

  async init() {
    await App.checkAuth();
    if (!App.currentUser) {
      window.location.href = '/login.html?redirect=/messages.html';
      return;
    }

    await this.fetchConversations();

    const params = new URLSearchParams(window.location.search);
    const targetConvId = params.get('conversationId');

    if (targetConvId) {
      await this.selectConversation(parseInt(targetConvId));
    } else if (this.conversations.length > 0) {
      await this.selectConversation(this.conversations[0].id);
    }

    this.setupSendForm();
    this.startPolling();
  },

  async fetchConversations() {
    try {
      const res = await fetch('/api/messages/conversations');
      const data = await res.json();
      if (data.success && data.data) {
        this.conversations = data.data;
        this.renderConversationList();
      }
    } catch (e) {}
  },

  renderConversationList() {
    const listEl = document.getElementById('conversations-list');
    if (!listEl) return;

    if (this.conversations.length === 0) {
      listEl.innerHTML = '<div style="padding: 24px; text-align: center; color: var(--text-muted); font-size: 0.875rem;">No conversations yet. Inquire about any artwork in the gallery to start messaging artists.</div>';
      return;
    }

    listEl.innerHTML = this.conversations.map(c => {
      const otherUser = (c.user1.id === App.currentUser.id) ? c.user2 : c.user1;
      const isActive = this.activeConversation && (this.activeConversation.id === c.id);

      return `
        <div class="conv-item" onclick="Messages.selectConversation(${c.id})" 
             style="padding: 12px 16px; border-bottom: 1px solid var(--border-subtle); cursor: pointer; background-color: ${isActive ? 'var(--bg-secondary)' : 'transparent'}; border-left: 3px solid ${isActive ? 'var(--color-green-primary)' : 'transparent'};">
          <div style="display: flex; justify-content: space-between; align-items: baseline; margin-bottom: 2px;">
            <strong style="font-size: 0.9375rem; color: var(--text-primary);">${otherUser.fullName}</strong>
            <span style="font-size: 0.75rem; color: var(--text-muted);">${App.formatDate(c.lastMessageAt)}</span>
          </div>
          <div style="font-size: 0.8125rem; color: var(--color-green-primary); margin-bottom: 2px;">
            ${c.artwork ? `Re: "${c.artwork.title}"` : 'General Inquiry'}
          </div>
        </div>
      `;
    }).join('');
  },

  async selectConversation(id) {
    this.activeConversation = this.conversations.find(c => c.id === id) || { id };
    this.renderConversationList();

    const threadHeader = document.getElementById('thread-header');
    const messagesContainer = document.getElementById('messages-thread');

    if (threadHeader) {
      const otherUser = (this.activeConversation.user1 && this.activeConversation.user1.id === App.currentUser.id)
        ? this.activeConversation.user2
        : this.activeConversation.user1;

      threadHeader.innerHTML = `
        <div>
          <h3 style="font-size: 1.125rem; margin: 0;">${otherUser ? otherUser.fullName : 'Direct Conversation'}</h3>
          <span style="font-size: 0.8125rem; color: var(--text-muted);">${this.activeConversation.artwork ? `Subject: ${this.activeConversation.artwork.title}` : ''}</span>
        </div>
      `;
    }

    await this.fetchMessages(id);
  },

  async fetchMessages(id) {
    const messagesContainer = document.getElementById('messages-thread');
    if (!messagesContainer) return;

    try {
      const res = await fetch(`/api/messages/conversations/${id}/messages`);
      const data = await res.json();
      if (data.success && data.data) {
        this.activeMessages = data.data;
        this.renderMessagesThread();
      }
    } catch (e) {}
  },

  renderMessagesThread() {
    const container = document.getElementById('messages-thread');
    if (!container) return;

    if (this.activeMessages.length === 0) {
      container.innerHTML = '<div style="text-align: center; color: var(--text-muted); padding: 40px;">No messages in this conversation yet.</div>';
      return;
    }

    container.innerHTML = this.activeMessages.map(m => {
      const isMe = m.sender.id === App.currentUser.id;

      let offerCard = '';
      if (m.offer) {
        const off = m.offer;
        const isOwner = off.offeredTo.id === App.currentUser.id;
        const isBuyer = off.offeredBy.id === App.currentUser.id;

        let offerActionButtons = '';
        if (off.status === 'PENDING') {
          if (isOwner) {
            offerActionButtons = `
              <div style="display: flex; gap: 8px; margin-top: 12px;">
                <button onclick="Messages.respondOffer(${off.id}, 'ACCEPTED')" class="btn btn-sm btn-primary">Accept Offer ($${off.offerAmount})</button>
                <button onclick="Messages.respondOffer(${off.id}, 'REJECTED')" class="btn btn-sm btn-danger-outline">Decline</button>
              </div>
            `;
          } else {
            offerActionButtons = `<span class="badge badge-pending" style="margin-top:8px;">Awaiting Artist Response</span>`;
          }
        } else if (off.status === 'ACCEPTED') {
          if (isBuyer) {
            offerActionButtons = `
              <div style="margin-top: 12px;">
                <span class="badge badge-approved" style="margin-bottom: 8px;">Offer Accepted!</span>
                <a href="/checkout.html?offerId=${off.id}" class="btn btn-sm btn-primary" style="width: 100%; text-align: center; display: block;">
                  Proceed to Checkout • ${App.formatCurrency(off.offerAmount)}
                </a>
              </div>
            `;
          } else {
            offerActionButtons = `<span class="badge badge-approved" style="margin-top:8px;">You Accepted this Offer</span>`;
          }
        } else if (off.status === 'REJECTED') {
          offerActionButtons = `<span class="badge badge-rejected" style="margin-top:8px;">Offer Declined</span>`;
        } else if (off.status === 'PURCHASED') {
          offerActionButtons = `<span class="badge badge-sold" style="margin-top:8px;">Artwork Acquired</span>`;
        }

        offerCard = `
          <div style="background-color: var(--bg-primary); border: 1px solid var(--border-medium); border-left: 4px solid var(--color-green-primary); padding: 12px 16px; border-radius: var(--radius-sm); margin-top: 8px;">
            <div style="display: flex; justify-content: space-between; align-items: baseline;">
              <strong style="font-size: 0.9375rem; color: var(--text-primary);">Negotiated Price Offer</strong>
              <span style="font-size: 1.125rem; font-weight: 700; color: var(--color-green-primary);">${App.formatCurrency(off.offerAmount)}</span>
            </div>
            <p style="font-size: 0.8125rem; color: var(--text-secondary); margin: 4px 0 0;">For: "${off.artwork.title}"</p>
            ${off.note ? `<p style="font-size: 0.8125rem; color: var(--text-muted); font-style: italic; margin: 4px 0 0;">Note: ${off.note}</p>` : ''}
            ${offerActionButtons}
          </div>
        `;
      }

      return `
        <div style="display: flex; flex-direction: column; align-items: ${isMe ? 'flex-end' : 'flex-start'}; margin-bottom: 16px;">
          <div style="max-width: 75%; background-color: ${isMe ? 'var(--bg-secondary)' : 'var(--bg-primary)'}; border: 1px solid var(--border-subtle); padding: 12px 16px; border-radius: var(--radius-sm);">
            <div style="font-size: 0.75rem; color: var(--text-muted); margin-bottom: 4px; display: flex; justify-content: space-between; gap: 16px;">
              <span><strong>${isMe ? 'You' : m.sender.fullName}</strong></span>
              <span>${App.formatDateTime(m.sentAt)}</span>
            </div>
            <div style="font-size: 0.9375rem; color: var(--text-primary); white-space: pre-wrap;">${m.content}</div>
            ${offerCard}
          </div>
        </div>
      `;
    }).join('');

    container.scrollTop = container.scrollHeight;
  },

  setupSendForm() {
    const form = document.getElementById('send-message-form');
    if (!form) return;

    form.addEventListener('submit', async (e) => {
      e.preventDefault();
      if (!this.activeConversation) return;

      const input = document.getElementById('message-content-input');
      const content = input.value.trim();
      if (!content) return;

      input.value = '';

      try {
        const res = await fetch(`/api/messages/conversations/${this.activeConversation.id}`, {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ content })
        });
        const data = await res.json();
        if (data.success) {
          await this.fetchMessages(this.activeConversation.id);
        }
      } catch (err) {
        App.showToast('Failed to send message', 'error');
      }
    });
  },

  async respondOffer(offerId, action) {
    try {
      const res = await fetch(`/api/messages/offer/${offerId}/respond`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ action })
      });
      const data = await res.json();

      if (data.success) {
        App.showToast(`Offer ${action.toLowerCase()} successfully`, 'success');
        await this.fetchMessages(this.activeConversation.id);
      } else {
        App.showToast(data.message || 'Error responding to offer', 'error');
      }
    } catch (e) {
      App.showToast('Network error responding to offer', 'error');
    }
  },

  startPolling() {
    if (this.pollInterval) clearInterval(this.pollInterval);
    this.pollInterval = setInterval(async () => {
      if (this.activeConversation) {
        await this.fetchMessages(this.activeConversation.id);
      }
    }, 5000);
  }
};
