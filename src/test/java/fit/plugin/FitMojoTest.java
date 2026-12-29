package fit.plugin;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertThrows;

import java.io.File;
import java.lang.reflect.Field;

import org.apache.maven.plugin.MojoFailureException;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class FitMojoTest {
	@Rule
	public TemporaryFolder folder = new TemporaryFolder();

	private final FitMojo mojo = new FitMojo();

	private void configure(String name, Object value) throws ReflectiveOperationException {
		Field field = FitMojo.class.getDeclaredField(name);
		field.setAccessible(true);
		field.set(mojo, value);
	}

	@Test
	public void skipDoesNotRequireFixturesOrCreateOutput() throws Exception {
		File output = new File(folder.getRoot(), "reports");
		configure("sourceDirectory", new File(folder.getRoot(), "missing"));
		configure("outputDirectory", output);
		configure("skipFitTests", true);

		mojo.execute();

		assertFalse(output.exists());
	}

	@Test
	public void missingFixturesStillFailByDefault() throws Exception {
		configure("sourceDirectory", new File(folder.getRoot(), "missing"));
		configure("outputDirectory", new File(folder.getRoot(), "reports"));

		MojoFailureException failure = assertThrows(MojoFailureException.class, mojo::execute);
		assertTrue(failure.getMessage().contains("does not exist"));
	}
}
