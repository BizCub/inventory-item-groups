multiloader {
    setMREnvironment(mrEnvs.clientOnly)
    setCFEnvironment(cfEnvs.client)

    configureLoaders {
        addDependency(
            dependency = getSimpleConfigLibDep(),
            isPublishDepEnabled = true
        )

        if (isFabric) {
            addDependency(
                dependency = getFabricApiDep(),
                isPublishDepEnabled = true,
                isPublishDepRequired = true
            )
            addDependency(
                dependency = getModMenuDep(),
                isPublishDepEnabled = true
            )
        }
    }
}
