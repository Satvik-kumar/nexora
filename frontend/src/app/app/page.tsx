'use client';

import React, { useEffect, useState } from 'react';
import Link from 'next/link';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Flag, MessageSquare, Plus, ThumbsUp } from 'lucide-react';
import { apiFetch, getCurrentUserId } from '@/lib/api';

const reportReasons = [
  { value: 'SPAM', label: 'Spam' },
  { value: 'FAKE_LISTING', label: 'Fake listing' },
  { value: 'BROKER', label: 'Broker posing as tenant' },
  { value: 'HARASSMENT', label: 'Harassment' },
  { value: 'SCAM', label: 'Scam' },
  { value: 'MISLEADING_JOB', label: 'Misleading job' },
  { value: 'IMPERSONATION', label: 'Impersonation' },
  { value: 'OTHER', label: 'Other' },
];

interface Post {
  id: string;
  authorId: string;
  lobbyId: string;
  lobbyName: string;
  authorName: string;
  authorVerificationStatus: string;
  postType: string;
  title: string;
  content: string;
  tags?: string;
  helpfulCount: number;
  acceptedCommentId?: string;
  createdAt: string;
}

interface Comment {
  id: string;
  authorId: string;
  parentId?: string;
  content: string;
  authorName: string;
  authorVerificationStatus: string;
  accepted: boolean;
  createdAt: string;
}

interface Lobby {
  id: string;
  name: string;
}

function getInitials(name: string) {
  return name
    .trim()
    .split(/\s+/)
    .slice(0, 2)
    .map((part) => part.charAt(0))
    .join('')
    .toUpperCase();
}

function PostDiscussion({ post }: { post: Post }) {
  const queryClient = useQueryClient();
  const [isOpen, setIsOpen] = useState(false);
  const [commentText, setCommentText] = useState('');
  const [replyTo, setReplyTo] = useState<string | null>(null);
  const [currentUserId, setCurrentUserId] = useState<string | null>(null);

  useEffect(() => {
    setCurrentUserId(getCurrentUserId());
  }, []);

  const commentsQuery = useQuery({
    queryKey: ['comments', post.id],
    queryFn: () => apiFetch<Comment[]>(`/posts/${post.id}/comments`),
    enabled: isOpen,
  });

  const addComment = useMutation({
    mutationFn: () =>
      apiFetch(`/posts/${post.id}/comments`, {
        method: 'POST',
        body: JSON.stringify({ content: commentText, parentId: replyTo }),
      }),
    onSuccess: async () => {
      setCommentText('');
      setReplyTo(null);
      await queryClient.invalidateQueries({ queryKey: ['comments', post.id] });
    },
  });

  const acceptAnswer = useMutation({
    mutationFn: (commentId: string) =>
      apiFetch(`/posts/${post.id}/comments/${commentId}/accept`, { method: 'POST' }),
    onSuccess: async () => {
      await Promise.all([
        queryClient.invalidateQueries({ queryKey: ['comments', post.id] }),
        queryClient.invalidateQueries({ queryKey: ['posts'] }),
      ]);
    },
  });

  const comments = commentsQuery.data ?? [];
  const rootComments = comments.filter((comment) => !comment.parentId);

  return (
    <div className="mt-4 border-t border-slate-100 pt-3">
      <button
        type="button"
        aria-expanded={isOpen}
        onClick={() => setIsOpen((open) => !open)}
        className="inline-flex items-center gap-1.5 text-xs font-semibold text-slate-500 hover:text-nexora-indigo"
      >
        <MessageSquare className="h-4 w-4" />
        {isOpen ? 'Hide discussion' : `Discuss${comments.length ? ` (${comments.length})` : ''}`}
      </button>

      {isOpen && (
        <div className="mt-4 space-y-4">
          {commentsQuery.isLoading ? (
            <p className="text-sm text-slate-500">Loading discussion...</p>
          ) : commentsQuery.isError ? (
            <p role="alert" className="text-sm text-rose-700">
              {commentsQuery.error instanceof Error ? commentsQuery.error.message : 'Could not load discussion.'}
            </p>
          ) : rootComments.length === 0 ? (
            <p className="text-sm text-slate-500">No replies yet. Start the discussion.</p>
          ) : (
            rootComments.map((comment) => {
              const replies = comments.filter((reply) => reply.parentId === comment.id);
              return (
                <div key={comment.id} className="space-y-3">
                  <div className="rounded-xl bg-slate-50 p-3">
                    <p className="text-sm text-slate-700">{comment.content}</p>
                    <div className="mt-2 flex flex-wrap items-center gap-3 text-xs text-slate-500">
                      <span className="font-medium text-slate-700">{comment.authorName}</span>
                      {comment.authorVerificationStatus === 'VERIFIED' && (
                        <span className="font-semibold text-teal-700">Verified</span>
                      )}
                      <time dateTime={comment.createdAt}>{new Date(comment.createdAt).toLocaleString()}</time>
                      {comment.accepted && (
                        <span className="font-semibold text-teal-700">Accepted answer</span>
                      )}
                      {currentUserId && (
                        <button
                          type="button"
                          onClick={() => setReplyTo(comment.id)}
                          className="font-semibold text-nexora-violet hover:underline"
                        >
                          Reply
                        </button>
                      )}
                      {currentUserId === post.authorId && post.postType === 'DOUBT' && !post.acceptedCommentId && (
                        <button
                          type="button"
                          onClick={() => acceptAnswer.mutate(comment.id)}
                          disabled={acceptAnswer.isPending}
                          className="font-semibold text-teal-700 hover:underline disabled:opacity-50"
                        >
                          Accept answer
                        </button>
                      )}
                    </div>
                  </div>
                  {replies.map((reply) => (
                    <div key={reply.id} className="ml-5 rounded-xl border-l-2 border-indigo-100 bg-white p-3">
                      <p className="text-sm text-slate-700">{reply.content}</p>
                      <div className="mt-2 flex flex-wrap gap-2 text-xs text-slate-500">
                        <span>{reply.authorName}</span>
                        {reply.authorVerificationStatus === 'VERIFIED' && (
                          <span className="font-semibold text-teal-700">Verified</span>
                        )}
                        <time dateTime={reply.createdAt}>{new Date(reply.createdAt).toLocaleString()}</time>
                      </div>
                    </div>
                  ))}
                </div>
              );
            })
          )}

          {currentUserId && (
            <form
              onSubmit={(event) => {
                event.preventDefault();
                addComment.mutate();
              }}
            >
              {replyTo && (
                <p className="mb-2 text-xs text-slate-500">
                  Replying to a member ·{' '}
                  <button type="button" onClick={() => setReplyTo(null)} className="font-semibold hover:underline">
                    Cancel
                  </button>
                </p>
              )}
              <textarea
                aria-label={replyTo ? 'Write a reply' : 'Write a comment'}
                value={commentText}
                onChange={(event) => setCommentText(event.target.value)}
                maxLength={4000}
                rows={2}
                required
                placeholder={replyTo ? 'Write a reply...' : 'Add to the discussion...'}
                className="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
              />
              {(addComment.isError || acceptAnswer.isError) && (
                <p role="alert" className="mt-2 text-sm text-rose-700">
                  {(addComment.error ?? acceptAnswer.error) instanceof Error
                    ? (addComment.error ?? acceptAnswer.error)?.message
                    : 'Could not update the discussion.'}
                </p>
              )}
              <button
                type="submit"
                disabled={!commentText.trim() || addComment.isPending}
                className="mt-2 rounded-lg bg-nexora-indigo px-3 py-1.5 text-xs font-semibold text-white hover:bg-indigo-900 disabled:opacity-50"
              >
                {addComment.isPending ? 'Posting...' : replyTo ? 'Reply' : 'Comment'}
              </button>
            </form>
          )}
        </div>
      )}
    </div>
  );
}

export default function AppHomePage() {
  const qc = useQueryClient();
  const [filter, setFilter] = useState('ALL');
  const [showComposer, setShowComposer] = useState(false);
  const [title, setTitle] = useState('');
  const [content, setContent] = useState('');
  const [postType, setPostType] = useState('DISCUSSION');
  const [lobbyId, setLobbyId] = useState('');
  const [reportingPostId, setReportingPostId] = useState('');
  const [reportReason, setReportReason] = useState('SPAM');
  const [reportDetails, setReportDetails] = useState('');
  const [reportNotice, setReportNotice] = useState('');

  const { data: posts = [], isLoading, isError: postsError, error: postsErrorValue } = useQuery({
    queryKey: ['posts', filter],
    queryFn: () => apiFetch<Post[]>(`/posts?type=${filter}`),
  });

  const { data: lobbies = [] } = useQuery({
    queryKey: ['my-lobbies'],
    queryFn: () => apiFetch<Lobby[]>('/lobbies/my'),
  });

  const createPost = useMutation({
    mutationFn: () =>
      apiFetch('/posts', {
        method: 'POST',
        body: JSON.stringify({
          lobbyId: lobbyId || lobbies[0]?.id,
          postType,
          title,
          content,
        }),
      }),
    onSuccess: () => {
      setShowComposer(false);
      setTitle('');
      setContent('');
      qc.invalidateQueries({ queryKey: ['posts'] });
    },
  });

  const helpfulMutation = useMutation({
    mutationFn: (id: string) => apiFetch(`/posts/${id}/helpful`, { method: 'POST' }),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['posts'] }),
  });

  const reportMutation = useMutation({
    mutationFn: () =>
      apiFetch('/reports', {
        method: 'POST',
        body: JSON.stringify({
          targetType: 'POST',
          targetId: reportingPostId,
          reason: reportReason,
          details: reportDetails,
        }),
      }),
    onSuccess: () => {
      setReportingPostId('');
      setReportDetails('');
      setReportNotice('Thanks. Your report has been sent to the moderation team.');
    },
  });

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-nexora-indigo">Home Feed</h1>
          <p className="text-sm text-slate-600">Updates across your campus, career, and locality lobbies.</p>
        </div>
        <button
          onClick={() => setShowComposer(!showComposer)}
          className="inline-flex items-center gap-2 rounded-xl bg-nexora-indigo px-4 py-2.5 text-sm font-semibold text-white hover:bg-indigo-900"
        >
          <Plus className="h-4 w-4" /> Create Post
        </button>
      </div>

      {reportNotice && (
        <p role="status" className="rounded-lg border border-teal-200 bg-teal-50 px-4 py-3 text-sm text-teal-800">
          {reportNotice}
        </p>
      )}

      {showComposer && (
        <div className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
          <h2 className="font-bold text-nexora-indigo">New Post</h2>
          <div className="mt-4 grid gap-3 sm:grid-cols-2">
            <select
              value={postType}
              onChange={(e) => setPostType(e.target.value)}
              className="rounded-lg border border-slate-300 px-3 py-2 text-sm"
            >
              <option value="DISCUSSION">Discussion</option>
              <option value="DOUBT">Doubt</option>
              <option value="OPPORTUNITY">Opportunity</option>
              <option value="LISTING">Locality Listing</option>
              <option value="EVENT">Event</option>
            </select>
            <select
              value={lobbyId || lobbies[0]?.id || ''}
              disabled={lobbies.length === 0}
              onChange={(e) => setLobbyId(e.target.value)}
              className="rounded-lg border border-slate-300 px-3 py-2 text-sm"
            >
              {lobbies.map((l) => (
                <option key={l.id} value={l.id}>{l.name}</option>
              ))}
            </select>
          </div>
          {lobbies.length === 0 && (
            <p className="mt-3 text-sm text-slate-600">
              Join a lobby before posting. <Link href="/app/explore" className="font-semibold text-nexora-violet hover:underline">Explore lobbies</Link>
            </p>
          )}
          <input
            placeholder="Title"
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            className="mt-3 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
          />
          <textarea
            placeholder="Share details, code context, or questions..."
            rows={3}
            value={content}
            onChange={(e) => setContent(e.target.value)}
            className="mt-3 w-full rounded-lg border border-slate-300 px-3 py-2 text-sm"
          />
          <div className="mt-3 flex justify-end gap-2">
            <button
              onClick={() => setShowComposer(false)}
              className="rounded-lg px-4 py-2 text-sm font-medium text-slate-600 hover:bg-slate-100"
            >
              Cancel
            </button>
            <button
              onClick={() => createPost.mutate()}
              disabled={createPost.isPending || !title.trim() || !content.trim() || lobbies.length === 0}
              className="rounded-lg bg-nexora-teal px-4 py-2 text-sm font-semibold text-white hover:bg-teal-700 disabled:opacity-50"
            >
              {createPost.isPending ? 'Publishing...' : 'Publish'}
            </button>
          </div>
          {createPost.isError && (
            <p role="alert" className="mt-3 text-sm text-rose-700">
              {createPost.error instanceof Error ? createPost.error.message : 'Could not publish your post.'}
            </p>
          )}
        </div>
      )}

      {/* Filters */}
      <div className="flex flex-wrap gap-2">
        {['ALL', 'DOUBT', 'DISCUSSION', 'LISTING', 'OPPORTUNITY', 'EVENT'].map((f) => (
          <button
            key={f}
            onClick={() => setFilter(f)}
            className={`rounded-full px-4 py-1.5 text-xs font-semibold transition ${
              filter === f
                ? 'bg-nexora-indigo text-white'
                : 'border border-slate-200 bg-white text-slate-600 hover:bg-slate-50'
            }`}
          >
            {f}
          </button>
        ))}
      </div>

      {/* Feed */}
      {isLoading ? (
        <div className="rounded-2xl border border-slate-200 bg-white p-8 text-center text-sm text-slate-500">
          Loading feed...
        </div>
      ) : postsError ? (
        <div role="alert" className="rounded-2xl border border-rose-200 bg-white p-8 text-center text-sm text-rose-700">
          {postsErrorValue instanceof Error ? postsErrorValue.message : 'Could not load the feed.'}
        </div>
      ) : posts.length === 0 ? (
        <div className="rounded-2xl border border-slate-200 bg-white p-8 text-center text-sm text-slate-500">
          No posts found in your joined lobbies for this filter.
        </div>
      ) : (
        <div className="space-y-4">
          {posts.map((post) => (
            <article key={post.id} className="rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
              <div className="flex items-center justify-between gap-3">
                <div className="flex min-w-0 items-center gap-3">
                  <span aria-hidden="true" className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-indigo-100 text-sm font-bold text-nexora-indigo">
                    {getInitials(post.authorName)}
                  </span>
                  <div className="min-w-0">
                    <p className="truncate text-sm font-semibold text-slate-900">{post.authorName}</p>
                    <p className="truncate text-xs text-slate-500">{post.lobbyName}</p>
                  </div>
                  {post.authorVerificationStatus === 'VERIFIED' && (
                    <span className="shrink-0 rounded-full bg-teal-50 px-2 py-1 text-[10px] font-semibold text-teal-700">
                      Verified
                    </span>
                  )}
                </div>
                <time dateTime={post.createdAt} className="shrink-0 text-xs text-slate-400">
                  {new Date(post.createdAt).toLocaleDateString()}
                </time>
              </div>
              <div className="mt-3">
                <span className="rounded-full bg-indigo-50 px-2.5 py-0.5 text-xs font-semibold text-nexora-indigo">
                  {post.postType}
                </span>
              </div>
              <h3 className="mt-3 text-lg font-bold text-slate-900">{post.title}</h3>
              <p className="mt-2 text-sm leading-relaxed text-slate-600">{post.content}</p>
              {post.tags && (
                <div className="mt-3 flex flex-wrap gap-1.5">
                  {post.tags.split(',').map((tag) => (
                    <span key={tag} className="rounded-md bg-slate-100 px-2 py-0.5 text-xs text-slate-600">
                      #{tag.trim()}
                    </span>
                  ))}
                </div>
              )}
              <div className="mt-4 flex items-center gap-4 border-t border-slate-100 pt-3">
                <button
                  onClick={() => helpfulMutation.mutate(post.id)}
                  disabled={helpfulMutation.isPending}
                  className="inline-flex items-center gap-1.5 text-xs font-semibold text-slate-600 hover:text-nexora-teal disabled:opacity-50"
                >
                  <ThumbsUp className="h-4 w-4" /> Helpful ({post.helpfulCount})
                </button>
                <button
                  type="button"
                  onClick={() => {
                    setReportingPostId(post.id);
                    setReportNotice('');
                    reportMutation.reset();
                  }}
                  className="inline-flex items-center gap-1.5 text-xs font-semibold text-slate-500 hover:text-rose-700"
                >
                  <Flag className="h-4 w-4" /> Report
                </button>
              </div>
              <PostDiscussion post={post} />
              {reportingPostId === post.id && (
                <form
                  onSubmit={(event) => {
                    event.preventDefault();
                    reportMutation.mutate();
                  }}
                  className="mt-4 rounded-xl border border-rose-100 bg-rose-50/50 p-4"
                >
                  <label className="block text-xs font-semibold text-slate-700">
                    Why are you reporting this post?
                    <select
                      value={reportReason}
                      onChange={(event) => setReportReason(event.target.value)}
                      className="mt-1 w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm font-normal"
                    >
                      {reportReasons.map((reason) => (
                        <option key={reason.value} value={reason.value}>{reason.label}</option>
                      ))}
                    </select>
                  </label>
                  <label className="mt-3 block text-xs font-semibold text-slate-700">
                    Details (optional)
                    <textarea
                      value={reportDetails}
                      onChange={(event) => setReportDetails(event.target.value)}
                      maxLength={1000}
                      rows={2}
                      className="mt-1 w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm font-normal"
                    />
                  </label>
                  {reportMutation.isError && (
                    <p role="alert" className="mt-2 text-sm text-rose-700">
                      {reportMutation.error instanceof Error ? reportMutation.error.message : 'Could not submit report.'}
                    </p>
                  )}
                  <div className="mt-3 flex justify-end gap-2">
                    <button
                      type="button"
                      onClick={() => setReportingPostId('')}
                      className="rounded-lg px-3 py-1.5 text-xs font-semibold text-slate-600 hover:bg-white"
                    >
                      Cancel
                    </button>
                    <button
                      type="submit"
                      disabled={reportMutation.isPending}
                      className="rounded-lg bg-rose-700 px-3 py-1.5 text-xs font-semibold text-white hover:bg-rose-800 disabled:opacity-50"
                    >
                      {reportMutation.isPending ? 'Sending...' : 'Submit report'}
                    </button>
                  </div>
                </form>
              )}
            </article>
          ))}
        </div>
      )}
    </div>
  );
}
