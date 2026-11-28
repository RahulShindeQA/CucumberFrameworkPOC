package com.rahulshinde.automation.common;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

import jakarta.mail.Address;
import jakarta.mail.Flags;
import jakarta.mail.Folder;
import jakarta.mail.Message;
import jakarta.mail.Multipart;
import jakarta.mail.Session;
import jakarta.mail.Store;

/** IMAPS mailbox helpers. Credentials come only from environment variables. */
public final class MailboxActions {
	private MailboxActions() {
	}

	public static Optional<EmailSummary> readLatestWithExactSubject(String exactSubject) throws Exception {
		if (exactSubject == null || exactSubject.isBlank())
			throw new IllegalArgumentException("Subject is required.");
		return withInbox(Folder.READ_ONLY, (store, inbox) -> matching(inbox, exactSubject).stream()
				.max(Comparator.comparing(MailboxActions::receivedAt)).map(MailboxActions::summary));
	}

	/** Dry-run by default. Actual deletion requires MAIL_DELETE_ENABLED=true. */
	public static int deleteWithExactSubject(String exactSubject, boolean dryRun) throws Exception {
		if (exactSubject == null || exactSubject.isBlank())
			throw new IllegalArgumentException("Subject is required.");
		if (!dryRun && !Boolean.parseBoolean(System.getenv("MAIL_DELETE_ENABLED"))) {
			throw new IllegalStateException("Set MAIL_DELETE_ENABLED=true to enable mailbox deletion.");
		}
		return withInbox(Folder.READ_WRITE, (store, inbox) -> {
			List<Message> matches = matching(inbox, exactSubject);
			if (!dryRun)
				for (Message message : matches)
					message.setFlag(Flags.Flag.DELETED, true);
			inbox.close(!dryRun);
			return matches.size();
		});
	}

	private static <T> T withInbox(int mode, MailAction<T> action) throws Exception {
		String host = requiredEnvironment("MAIL_HOST");
		String username = requiredEnvironment("MAIL_USERNAME");
		String password = requiredEnvironment("MAIL_PASSWORD");
		Properties properties = new Properties();
		properties.put("mail.store.protocol", "imaps");
		properties.put("mail.imaps.host", host);
		properties.put("mail.imaps.port", System.getenv().getOrDefault("MAIL_PORT", "993"));
		properties.put("mail.imaps.ssl.enable", "true");
		Session session = Session.getInstance(properties);
		Store store = session.getStore("imaps");
		Folder inbox = null;
		try {
			store.connect(host, username, password);
			inbox = store.getFolder("INBOX");
			inbox.open(mode);
			return action.run(store, inbox);
		} finally {
			if (inbox != null && inbox.isOpen())
				inbox.close(false);
			if (store.isConnected())
				store.close();
		}
	}

	private static List<Message> matching(Folder inbox, String exactSubject) throws Exception {
		List<Message> matches = new ArrayList<>();
		for (Message message : inbox.getMessages()) {
			if (exactSubject.equals(message.getSubject()))
				matches.add(message);
		}
		return matches;
	}

	private static EmailSummary summary(Message message) {
		try {
			Address[] senders = message.getFrom();
			String sender = senders == null || senders.length == 0 ? "" : senders[0].toString();
			return new EmailSummary(sender, message.getSubject(), receivedAt(message), bodyText(message.getContent()));
		} catch (Exception e) {
			throw new IllegalStateException("Could not read email content.", e);
		}
	}

	private static Instant receivedAt(Message message) {
		try {
			return message.getReceivedDate() == null ? Instant.EPOCH : message.getReceivedDate().toInstant();
		} catch (Exception e) {
			throw new IllegalStateException("Could not read email timestamp.", e);
		}
	}

	private static String bodyText(Object content) throws Exception {
		if (content instanceof String text)
			return text;
		if (content instanceof Multipart multipart) {
			StringBuilder text = new StringBuilder();
			for (int index = 0; index < multipart.getCount(); index++) {
				Object part = multipart.getBodyPart(index).getContent();
				if (part instanceof String value)
					text.append(value).append('\n');
				else if (part instanceof Multipart)
					text.append(bodyText(part));
			}
			return text.toString();
		}
		return "";
	}

	private static String requiredEnvironment(String name) {
		String value = System.getenv(name);
		if (value == null || value.isBlank())
			throw new IllegalStateException("Set " + name + " to use mailbox helpers.");
		return value;
	}

	@FunctionalInterface
	private interface MailAction<T> {
		T run(Store store, Folder inbox) throws Exception;
	}
}
