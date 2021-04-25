import io.{CorruptedSimulationFileException, FileManager}


class FileManagerTest extends UnitSpec {

  "FileManager.loadGame" should "be able to load a correctly formatted file" in {

    val fileManager = new FileManager
    val simulation = fileManager.loadSimulation("src/main/scala/io/defaultSave.txt")

    withClue("Didn't get the rght space width (should be 900 in default save)") {
      simulation.spaceW should equal (900)
    }

    assert(simulation.individuals.length == 20)

    assertThrows[CorruptedSimulationFileException] {
      fileManager.loadSimulation("src/main/scala/io/emptySave.txt")
    }

    assertThrows[CorruptedSimulationFileException] {
      fileManager.loadSimulation("src/main/scala/io/faultySave.txt")
    }

  }

}