  # noqa: E501

from __future__ import annotations
import pprint
import re  # noqa: F401
import json

from pydantic import BaseModel, ConfigDict, Field, StrictInt, StrictStr
from typing import Any, ClassVar, Dict, List, Optional
from wxcount_iam_client.models.json_node import JsonNode
from typing import Optional, Set
from typing_extensions import Self
from pydantic_core import to_jsonable_python

class PlatformConfigResponse(BaseModel):
     # noqa: E501
    config_key: Optional[StrictStr] = Field(default=None, alias="configKey")
    config_value: Optional[JsonNode] = Field(default=None, alias="configValue")
    description: Optional[StrictStr] = None
    id: Optional[StrictInt] = None
    updated_at: Optional[StrictStr] = Field(default=None, alias="updatedAt")
    __properties: ClassVar[List[str]] = ["configKey", "configValue", "description", "id", "updatedAt"]

    model_config = ConfigDict(
        validate_by_name=True,
        validate_by_alias=True,
        validate_assignment=True,
        protected_namespaces=(),
    )

    def to_str(self) -> str:

        return pprint.pformat(self.model_dump(by_alias=True))

    def to_json(self) -> str:

        return json.dumps(to_jsonable_python(self.to_dict()))

    @classmethod
    def from_json(cls, json_str: str) -> Optional[Self]:

        return cls.from_dict(json.loads(json_str))

    def to_dict(self) -> Dict[str, Any]:

        excluded_fields: Set[str] = set([
        ])

        _dict = self.model_dump(
            by_alias=True,
            exclude=excluded_fields,
            exclude_none=True,
        )

        if self.config_value:
            _dict['configValue'] = self.config_value.to_dict()
        return _dict

    @classmethod
    def from_dict(cls, obj: Optional[Dict[str, Any]]) -> Optional[Self]:

        if obj is None:
            return None

        if not isinstance(obj, dict):
            return cls.model_validate(obj)

        _obj = cls.model_validate({
            "configKey": obj.get("configKey"),
            "configValue": JsonNode.from_dict(obj["configValue"]) if obj.get("configValue") is not None else None,
            "description": obj.get("description"),
            "id": obj.get("id"),
            "updatedAt": obj.get("updatedAt")
        })
        return _obj
