/*
 * Copyright (c) 2026 Yiting Qiang
 * SPDX-License-Identifier: MPL-2.0
 */
package com.wxcount.iam.core.acl;

import com.wxcount.common.exception.NotFoundException;
import com.wxcount.iam.sdk.api.iam.IamTeamChainApi;
import com.wxcount.iam.sdk.enums.ChainNode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AnchorChainTest {

  private static final String TEAM_ROOT = "200";
  private static final String TEAM_HEGUIGUI = "201";
  private static final String TEAM_MISSING = "777";

  private final StubTeamChainApi teamChainApi = new StubTeamChainApi();

  AnchorChainTest() {
    teamChainApi.rootTeamId = TEAM_ROOT;
    teamChainApi.teamPaths.put(TEAM_ROOT, TEAM_ROOT);
    teamChainApi.teamPaths.put(TEAM_HEGUIGUI, TEAM_ROOT + "." + TEAM_HEGUIGUI);
  }

  @Test
  @DisplayName("of：祖先链每一级一个（团队, 类型锚点）节点，自身在前；末尾接根团队实例节点")
  void of_buildsAnchorsThenRootInstance() {
    List<ChainNode> chain =
        AnchorChain.of(List.of(TEAM_HEGUIGUI, TEAM_ROOT), TEAM_ROOT, ResourceType.IAM_USER.name());

    assertThat(chain)
        .containsExactly(
            ChainNode.scoped(TEAM_HEGUIGUI, "IAM_USER"),
            ChainNode.scoped(TEAM_ROOT, "IAM_USER"),
            ChainNode.instance("IAM_TEAM", TEAM_ROOT));
  }

  @Test
  @DisplayName("requireAncestorTeamIds：团队存在 → 返回祖先链（自身在前、根在后）")
  void requireAncestorTeamIds_returnsChain() {
    List<String> ancestors = AnchorChain.requireAncestorTeamIds(teamChainApi, TEAM_HEGUIGUI);

    assertThat(ancestors).containsExactly(TEAM_HEGUIGUI, TEAM_ROOT);
  }

  @Test
  @DisplayName("requireAncestorTeamIds：团队不存在或属他租户 → 404 TeamErrorCode.NOT_FOUND（不返回空链）")
  void requireAncestorTeamIds_missingTeamThrows404() {
    assertThatThrownBy(() -> AnchorChain.requireAncestorTeamIds(teamChainApi, TEAM_MISSING))
        .isInstanceOf(NotFoundException.class)
        .hasMessageContaining(TEAM_MISSING);
  }

  @Test
  @DisplayName("resolve：取祖先链 + 构链一次完成；团队不存在时同样 404")
  void resolve_combinesLookupAndBuild() {
    assertThat(AnchorChain.resolve(teamChainApi, TEAM_HEGUIGUI, ResourceType.IAM_USER.name()))
        .hasSize(3)
        .startsWith(ChainNode.scoped(TEAM_HEGUIGUI, "IAM_USER"));
    assertThat(teamChainApi.ancestorCalls).containsExactly(TEAM_HEGUIGUI);

    assertThatThrownBy(() -> AnchorChain.resolve(teamChainApi, TEAM_MISSING, "IAM_USER"))
        .isInstanceOf(NotFoundException.class);
  }

  private static final class StubTeamChainApi implements IamTeamChainApi {
    private final Map<String, String> teamPaths = new HashMap<>();
    private final List<String> ancestorCalls = new ArrayList<>();
    String rootTeamId;

    @Override
    public List<String> getAncestorTeamIds(String teamId) {
      ancestorCalls.add(teamId);
      String path = teamPaths.get(teamId);
      if (path == null) {
        return List.of();
      }
      List<String> result = new ArrayList<>();
      String[] labels = path.split("\\.");
      for (int i = labels.length; i >= 1; i--) {
        result.add(labels[i - 1]);
      }
      return result;
    }

    @Override
    public String getRootTeamId() {
      return rootTeamId;
    }
  }
}
